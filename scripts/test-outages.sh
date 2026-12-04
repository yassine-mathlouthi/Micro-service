#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
engine=${CONTAINER_ENGINE:-docker}
base=${BASE_URL:-http://localhost:8080}
course=${1:?Usage: bash scripts/test-outages.sh ID_COURS}
[[ $course =~ ^[1-9][0-9]*$ ]] || { echo 'ID de cours invalide.' >&2; exit 1; }
report=outage-report.json
results=()
stopped=

compose() { "$engine" compose "$@"; }
restore() {
  if [[ -n $stopped ]]; then
    local containers=()
    mapfile -t containers < <(compose ps -a -q "$stopped")
    ((${#containers[@]})) && "$engine" start "${containers[@]}"
  fi
}
trap restore EXIT
trap 'exit 1' INT TERM

request() {
  read -r code seconds < <(curl -sS --max-time 25 -o /dev/null -w '%{http_code} %{time_total}\n' \
    "$base/api/demo/courses/$course") || return 1
}

record() {
  local test=$1 phase=$2 expected=$3
  results+=("$(jq -nc --arg test "$test" --arg phase "$phase" --argjson code "$code" \
    --argjson expected "$expected" --argjson seconds "$seconds" \
    '{test:$test,phase:$phase,code:$code,expected:$expected,ms:($seconds*1000|round)}')")
  echo "$test · $phase : HTTP $code"
}

await_status() {
  local expected=$1
  for ((i=0; i<25; i++)); do
    if request && [[ $code == "$expected" ]]; then return 0; fi
    sleep 2
  done
  return 1
}

# TEST PANNE / REPRISE : arrête et relance le composant, puis vérifie 200 → 503 → 200.
outage() {
  local service=$1 test=$2
  await_status 200
  record "$test" Avant 200
  stopped=$service
  compose stop "$service"
  await_status 503
  record "$test" Panne 503
  restore
  stopped=
  await_status 200
  record "$test" Reprise 200
}

outage course-service 'Service cours'
outage course-db 'MySQL cours'
printf '%s\n' "${results[@]}" | jq -s . > "$report"
echo "Rapport à importer dans Tests : $report"
