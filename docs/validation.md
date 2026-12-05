# Validation — quoi montrer

## Avant la séance

1. Démarrer la stack et lancer `bash scripts/test-demo.sh`. Noter l'ID du cours affiché.
2. Lancer `bash scripts/test-outages.sh ID_DU_COURS`. Importer `outage-report.json` dans l'onglet **Tests**. Le rapport affiche le résultat réel avant, pendant et après l'arrêt du service cours puis de son MySQL (`200 → 503 → 200`).
3. Ouvrir GitHub sur [la branche et ses commits](https://github.com/yassine-mathlouthi/Micro-service/commits/microservices/), le Kanban Jira et les outils depuis la page Station Ski. Déposer [le support PDF](support.pdf) sur Classroom avant l'échéance.

## Démo

1. **Station** : modifier un skieur, faire une recherche, filtrer les cours, puis inscrire un skieur. Le `POST` accepte la commande ; le `GET` lit la projection MySQL une fois l'événement traité.
2. **Tests** : saisir l'ID du cours. Montrer **Équilibrage** (deux instances), **Limite 5/s** (`429`), **Circuit breaker** (`503`, puis circuit `OPEN`) et le rapport de reprise. Les boutons latence, réponse incorrecte et erreur réseau exécutent de vrais appels HTTP vers les scénarios du profil `demo`.
3. **Outils** : dans [Eureka](http://localhost:8761), montrer les services et les deux instances du cours ; dans [Axon](http://localhost:8024), le contexte `default` ; dans [Grafana](http://localhost:3000/d/station-ski/station-ski), les fallbacks ; dans [Zipkin](http://localhost:9411), chercher une trace de `registration-service` après un test. [Prometheus](http://localhost:9090/targets) montre les cibles. [Swagger](http://localhost:8080/swagger-ui/index.html) montre les trois API.

**Si on demande « ça redémarre ? »** Un arrêt volontaire est suivi d'un redémarrage par le script. Compose redémarre un processus Java qui quitte en erreur. La reprise d'une requête se fait sans redémarrer le service Inscriptions : le circuit reteste après 8 secondes, et le pool JDBC se reconnecte quand MySQL revient. Le fallback ne renvoie pas de faux succès : une inscription dont le cours n'est pas vérifié n'est pas envoyée à Axon.

## Où cliquer dans le code

| Question | Fichier |
|---|---|
| Gateway | [`ApiGateway.java`](../api-gateway/src/main/java/tn/stationski/gateway/ApiGateway.java) : routes `lb://` |
| REST exposé | [`SkierController.java`](../skier-service/src/main/java/tn/stationski/skier/SkierController.java), [`CourseController.java`](../course-service/src/main/java/tn/stationski/course/CourseController.java), [`RegistrationController.java`](../registration-service/src/main/java/tn/stationski/registration/RegistrationController.java) |
| REST entre services et équilibrage | [`CourseClient.java`](../registration-service/src/main/java/tn/stationski/registration/CourseClient.java) : Feign sans URL fixe ; [`pom.xml`](../registration-service/pom.xml) : Spring Cloud LoadBalancer ; [`compose.yml`](../compose.yml) : deux réplicas |
| Retry (3 tentatives, 500 ms), limite et circuit | [`registration-service.yml`](../config-server/src/main/resources/config/registration-service.yml) et [`ResilientLookup.java`](../registration-service/src/main/java/tn/stationski/registration/ResilientLookup.java) |
| Micrometer | [`ResilientLookup.java`](../registration-service/src/main/java/tn/stationski/registration/ResilientLookup.java) : `station.lookup.fallback` ; [`prometheus.yml`](../ops/prometheus.yml) : collecte |
| Agrégat et CQRS | [`RegistrationAggregate.java`](../registration-service/src/main/java/tn/stationski/registration/RegistrationAggregate.java) : commande → événement ; [`RegistrationProjector.java`](../registration-service/src/main/java/tn/stationski/registration/RegistrationProjector.java) : projection et `@QueryHandler` |
| Interface | [`static/`](../api-gateway/src/main/resources/static) : CRUD, recherche, filtre et page Tests |

## Jira et excellence

**Jira** : créer un projet Kanban, importer [les six tickets CSV](jira-tickets.csv) ou les saisir à la main, puis ajouter les liens des commits correspondants.

**Excellence** : montrer séparément le CRUD avec recherche/filtre, la page de tests et une analyse SonarQube.

```bash
docker compose --profile quality up -d sonarqube
```

Ouvrir [SonarQube](http://localhost:9000), se connecter avec `admin/admin` au premier démarrage, changer le mot de passe et créer le projet `station-ski` et un token d'analyse. Avec `SONAR_TOKEN` défini dans le terminal :

```bash
mvn verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
  -Dsonar.projectKey=station-ski -Dsonar.host.url=http://localhost:9000
```

Ouvrir [le résultat de l'analyse](http://localhost:9000/dashboard?id=station-ski). `mvn verify` génère le rapport JaCoCo que SonarQube importe automatiquement. La couverture mesure les tests Maven, pas les scénarios visuels ni les scripts de panne. Ne pas ajouter le token au dépôt.
