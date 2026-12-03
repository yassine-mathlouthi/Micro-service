# Station Ski — TP Microservices

Trois services métier : **skieurs**, **cours** et **inscriptions**. Inscriptions vérifie les deux références avec OpenFeign ; Axon sépare l'écriture et la lecture. Chaque service dispose de son propre MySQL.

## Démarrer

Prérequis : JDK 21+, Maven 3.9+, Docker et Compose. Les scripts utilisent aussi Bash, `curl` et `jq`. Aucun Node.js requis.

```bash
git switch microservices
mvn verify
docker compose up -d --build
```

Ouvrir **[Station Ski](http://localhost:8080)**. Attendre que les trois services métier apparaissent dans [Eureka](http://localhost:8761), avec deux instances de `COURSE-SERVICE`.

Avec Podman, utiliser `podman compose` et `CONTAINER_ENGINE=podman` pour le script de panne. Si les vérifications de santé échouent avec `crun` / `oom_score_adj`, démarrer avec `START_CONDITION=service_started podman compose up -d --build`, puis attendre Eureka.

```bash
bash scripts/test-demo.sh            # crée les données de démo et affiche l'ID du cours
bash scripts/test-outages.sh 1       # remplacer 1 par cet ID ; redémarre les dépendances
docker compose down                 # sans -v : conserve les données
```

**[Guide de validation](docs/validation.md)** — démo, emplacements du code, Jira et SonarQube.

Cette branche est une version locale pour le TP : seules les fonctionnalités skieurs/cours/inscriptions sont reprises. Le projet complet reste sur `develop`. Pas de migration des anciennes données ni d'authentification de production ; les ports sont publiés uniquement sur `127.0.0.1`.
