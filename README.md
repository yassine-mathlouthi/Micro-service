# Station Ski — TP Microservices

Trois services métier : **skieurs**, **cours** et **inscriptions**. Inscriptions vérifie les deux références avec OpenFeign ; Axon sépare l'écriture et la lecture. Chaque service dispose de son propre MySQL.

## Demain : redémarrer après avoir fermé le PC

Prérequis : JDK 21+, Maven 3.9+, Docker et Compose. Les scripts utilisent aussi Bash, `curl` et `jq`. Aucun Node.js requis.

```bash
cd Micro-service
git switch microservices
git pull --ff-only
mvn verify
docker compose up -d --build
```

Ouvrir **[Station Ski](http://localhost:8080)**. Attendre que les trois services métier apparaissent dans [Eureka](http://localhost:8761), avec deux instances de `COURSE-SERVICE`.

**Sur ce PC, utiliser Podman à la place de la commande Docker** (le service Docker n'est pas lancé) :

```bash
systemctl --user start podman.socket
START_CONDITION=service_started podman compose up -d --build
podman compose --profile quality up -d sonarqube
```

`START_CONDITION` contourne les vérifications de santé bloquées par `crun` sur ce PC. Après le démarrage, attendre Eureka ; les conteneurs peuvent mettre une minute ou plus à être prêts. Ne pas utiliser `compose down -v` : cela efface les bases et l'analyse SonarQube.

## Démo dans l'ordre

1. **Station** : créer/modifier un skieur, tester la recherche et le filtre des cours, puis inscrire un skieur à un cours.
2. **Tests** : utiliser le cours **ID 3** sur ce PC. Lancer Équilibrage (deux instances), Limite 5/s (`429`), Circuit breaker (`503` puis `OPEN`), puis les autres scénarios. Importer le fichier `outage-report.json` déjà généré à la racine du dépôt : il montre **`200 → 503 → 200`** pour l'arrêt du service Cours et celui de son MySQL.
3. **Outils** : montrer [Swagger](http://localhost:8080/swagger-ui/index.html), [Eureka](http://localhost:8761), [Axon](http://localhost:8024), [Grafana](http://localhost:3000/d/station-ski/station-ski), [Zipkin](http://localhost:9411) et [SonarQube](http://localhost:9000/dashboard?id=station-ski). Dans Zipkin, chercher `registration-service` après un appel ; dans Grafana, montrer la courbe des fallbacks.
4. **Rendu** : montrer [les commits GitHub](https://github.com/yassine-mathlouthi/Micro-service/commits/microservices/) et le Kanban Jira. [CSV Jira à importer](docs/jira-tickets.csv) · [PDF à déposer sur Classroom](docs/support.pdf).

Sur une installation neuve ou si le rapport manque :

```bash
bash scripts/test-demo.sh              # crée les données et affiche l'ID du cours
CONTAINER_ENGINE=podman bash scripts/test-outages.sh 3  # remplacer 3 par l'ID affiché
```

Avec Docker, omettre `CONTAINER_ENGINE=podman`. **Vérifié sur ce PC :** 5 tests Maven, deux réplicas utilisés, reprise réelle après les deux pannes et quality gate SonarQube OK.

## Où cliquer si on te demande le code

| Question | Fichier |
|---|---|
| Gateway et équilibrage | [`ApiGateway.java`](api-gateway/src/main/java/tn/stationski/gateway/ApiGateway.java) (`lb://`) et [`compose.yml`](compose.yml) (deux réplicas Cours) |
| REST entre services | [`CourseClient.java`](registration-service/src/main/java/tn/stationski/registration/CourseClient.java) et [`SkierClient.java`](registration-service/src/main/java/tn/stationski/registration/SkierClient.java) (`@FeignClient`) |
| REST exposé | [`SkierController.java`](skier-service/src/main/java/tn/stationski/skier/SkierController.java), [`CourseController.java`](course-service/src/main/java/tn/stationski/course/CourseController.java), [`RegistrationController.java`](registration-service/src/main/java/tn/stationski/registration/RegistrationController.java) |
| Résilience et métrique Micrometer | [`ResilientLookup.java`](registration-service/src/main/java/tn/stationski/registration/ResilientLookup.java) et [`registration-service.yml`](config-server/src/main/resources/config/registration-service.yml) |
| Agrégat et projection CQRS | [`RegistrationAggregate.java`](registration-service/src/main/java/tn/stationski/registration/RegistrationAggregate.java) et [`RegistrationProjector.java`](registration-service/src/main/java/tn/stationski/registration/RegistrationProjector.java) |
| Interface et tests | [`static/`](api-gateway/src/main/resources/static) et [`scripts/`](scripts) |

**À retenir :** OpenFeign vérifie le skieur et le cours avant d'envoyer la commande à Axon. Axon publie un événement et la projection MySQL alimente le `GET`. En cas de panne, pas de fausse confirmation : le fallback renvoie `503`. Le circuit reteste après 8 s ; le pool JDBC se reconnecte quand MySQL revient. Le script redémarre uniquement le composant qu'il a arrêté.

Voir le [guide détaillé](docs/validation.md) pour relancer SonarQube ou revoir les étapes de la démo.

Cette branche est une version locale pour le TP : seules les fonctionnalités skieurs/cours/inscriptions sont reprises. Le projet complet reste sur `develop`. Pas de migration des anciennes données ni d'authentification de production ; les ports sont publiés uniquement sur `127.0.0.1`.
