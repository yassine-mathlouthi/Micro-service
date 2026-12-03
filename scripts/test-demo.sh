#!/usr/bin/env bash
set -euo pipefail
base=${BASE_URL:-http://localhost:8080}
tmp=$(mktemp -d)
trap 'find "$tmp" -maxdepth 1 -type f -delete; rmdir "$tmp"' EXIT

get() { curl -fsS --max-time 25 "$base/api/$1"; }
send() { curl -fsS --max-time 25 -X "$1" -H 'Content-Type: application/json' -d "$3" "$base/api/$2"; }
status() { curl -sS --max-time 25 -o "$2" -w '%{http_code}' "$base/api/$1"; }

skier=$(send POST skiers '{"firstName":"Inès","lastName":"Démo","city":"Tunis"}' | jq -er .id)
course=$(send POST courses '{"name":"Initiation démo","level":1}' | jq -er .id)
send PUT "skiers/$skier" '{"firstName":"Inès","lastName":"Démo","city":"Ariana"}' | jq -e '.city == "Ariana"' >/dev/null
extra=$(send POST courses '{"name":"Cours à supprimer","level":2}' | jq -er .id)
curl -fsS -X DELETE "$base/api/courses/$extra"
[[ $(status "courses/$extra" "$tmp/missing") == 404 ]]
echo 'OK — REST/CRUD via Gateway'

body="{\"skierId\":$skier,\"courseId\":$course}"
id=$(send POST registrations "$body" | jq -er .id)
[[ $(send POST registrations "$body" | jq -er .id) == "$id" ]]
for ((try=0; try<15; try++)); do
  if get registrations | jq -e --arg id "$id" '[.[] | select(.id == $id)] | length == 1' >/dev/null; then
    break
  fi
  sleep 1
done
[[ $try -lt 15 ]]
echo 'OK — Axon : commande, projection MySQL, pas de doublon'

for i in {1..4}; do
  get "demo/courses/$course" | jq -er .instance
  sleep .25
done | sort -u > "$tmp/instances"
[[ $(wc -l < "$tmp/instances") -ge 2 ]]
echo "OK — Load balancing : $(paste -sd, "$tmp/instances")"

sleep 1
pids=()
for i in {1..16}; do
  status "demo/courses/$course" "$tmp/rate-$i.json" > "$tmp/status-$i" &
  pids+=("$!")
done
for pid in "${pids[@]}"; do wait "$pid"; done
grep -qx 429 "$tmp"/status-*
grep -qx 200 "$tmp"/status-*
if grep -qvE '^(200|429)$' "$tmp"/status-*; then exit 1; fi
echo 'OK — Limite : blocage HTTP 429'

for scenario in invalid network slow; do
  start=$SECONDS
  [[ $(status "demo/fault/$scenario" "$tmp/$scenario") == 503 ]]
  jq -e '.detail | contains("indisponible")' "$tmp/$scenario" >/dev/null
  if [[ $scenario == slow ]]; then [[ $((SECONDS - start)) -ge 5 ]]; fi
  echo "OK — $scenario : fallback HTTP 503"
done

for ((i=0; i<4; i++)); do
  [[ $(status demo/fault/unavailable "$tmp/breaker") == 503 ]]
  if jq -e '.detail | contains("OPEN")' "$tmp/breaker" >/dev/null; then break; fi
done
[[ $i -lt 4 ]]
echo 'OK — Circuit breaker ouvert'
echo "ID du cours pour les tests de panne : $course"
