# Observabilité & Monitoring — AffiliateLink

Documentation pédagogique locale pour le thème : **« Production-ready features : Observability, Metrics & Tracing »**.

---

## 1. Architecture complète

```text
  +-------------------+        OTLP HTTP (:4318/v1/traces)       +--------------------+
  |                   | ---------------------------------------> |   Jaeger (:16686)  |
  |   AffiliateLink   |                                          +--------------------+
  |  Spring Boot 4.1  |
  |    (port 8080)    | <----- scrape toutes les 5s ------------- +--------------------+
  |                   |        GET /actuator/prometheus          | Prometheus (:9090) |
  +---------+---------+                                          +---------+----------+
            |                                                              ^
            | Logs JSON structurés (ECS + traceId / spanId)                | PromQL
            v                                                              |
     Console / Stdout                                            +---------+----------+
                                                                 |  Grafana (:3000)   |
                                                                 +--------------------+
```

### Base de données du projet
> **Note environnement :** ce dépôt utilise **PostgreSQL 17** (`docker-compose.yml`, `pom.xml`, migrations Flyway `db/migration/postgresql`). Toute la stack d'observabilité a été branchée sans altérer PostgreSQL ni la logique métier existante.

---

## 2. Rôle de chaque outil

| Outil | Rôle |
| --- | --- |
| **Spring Boot Actuator** | Expose les endpoints opérationnels : santé (`health`, sondes `liveness`/`readiness`), métadonnées (`info`), métriques brutes (`metrics`) et format Prometheus (`prometheus`). |
| **Micrometer** | Couche d'abstraction Java des métriques (HTTP, JVM, CPU, mémoire) et d'observation (`@Observed`). Permet ici de compter les clics d'affiliation (`affiliate.clicks`). |
| **Prometheus** | Base de données temporelle qui interroge (`scrape`) `GET /actuator/prometheus` toutes les **5 secondes** et stocke les séries temporelles. |
| **Grafana** | Interface de visualisation connectée automatiquement à Prometheus pour afficher le trafic HTTP, la latence moyenne et P95, le taux d'erreurs, le CPU/JVM et les clics d'affiliation. |
| **Logging structuré (ECS)** | Produit des logs JSON lisibles par machine contenant automatiquement `traceId` et `spanId` pour corréler logs et traces, sans jamais exposer mots de passe ou JWT. |
| **Micrometer Tracing + OpenTelemetry + Jaeger** | Génère des spans distribués (`traceId` / `spanId`), les exporte en OTLP HTTP vers Jaeger et permet d'identifier visuellement les opérations lentes. |

---

## 3. URLs et ports

| Service | URL | Identifiants / Accès |
| --- | --- | --- |
| Application AffiliateLink | http://localhost:8080 | API protégée par JWT (`SecurityConfig`) |
| Actuator Health | http://localhost:8080/actuator/health | Public (`show-details=when_authorized`) |
| Liveness probe | http://localhost:8080/actuator/health/liveness | Public |
| Readiness probe | http://localhost:8080/actuator/health/readiness | Public |
| Actuator Info | http://localhost:8080/actuator/info | Public |
| Actuator Prometheus | http://localhost:8080/actuator/prometheus | Public (scrapé par Prometheus) |
| Actuator Metrics | http://localhost:8080/actuator/metrics | Réservé au rôle `ADMIN` (JWT requis) |
| Prometheus UI & Targets | http://localhost:9090/targets | Sans authentification (local) |
| Grafana UI | http://localhost:3000 | `admin` / `admin` |
| Jaeger UI | http://localhost:16686 | Sans authentification (local) |

---

## 4. Commandes de démarrage

### A. Démarrer la stack Docker (PostgreSQL, Prometheus, Grafana, Jaeger)
```powershell
docker compose up -d
docker compose ps
```

### B. Démarrer l'application Spring Boot en mode démonstration (`demo`)
Le profil `demo` active le sampling à **100 %** et les endpoints `/api/demo/slow` et `/api/demo/fast` :
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

### C. Démarrer l'application en mode normal (simulation désactivée, sampling 10 %)
```powershell
.\mvnw.cmd spring-boot:run
```

---

## 5. Fichiers créés et modifiés

### Fichiers modifiés
- `pom.xml` : ajout de `spring-boot-starter-actuator`, `micrometer-registry-prometheus`, `spring-boot-starter-opentelemetry`, `spring-boot-starter-aspectj` (et starters de test).
- `src/main/resources/application.properties` : configuration Actuator, sondes liveness/readiness, histogrammes HTTP, export OTLP, sampling 10 % et logs structurés ECS sans niveau `TRACE` sur Security.
- `src/main/java/com/affiliateLink/security/config/SecurityConfig.java` : ouverture contrôlée des sondes publiques + `/actuator/prometheus`, restriction de `/actuator/**` (dont `/actuator/metrics`) à `ROLE_ADMIN`.
- `src/main/java/com/affiliateLink/affiliate/Service/Impl/ClickTrackingServiceImpl.java` : compteur Micrometer `affiliate.clicks` (`affiliate_clicks_total`), `@Observed`, log structuré sûr.
- `src/main/java/com/affiliateLink/affiliate/Service/Impl/ConversionServiceImpl.java`, `ParticipationServiceImpl.java`, `CommissionServiceImpl.java`, `OfferServiceImpl.java`, `CampaignServiceImpl.java`, `AuthService.java` : instrumentation `@Observed` (et log d'audit sûr dans `AuthService` sans mot de passe ni JWT).
- `docker-compose.yml` : ajout des services `prometheus`, `grafana` et `jaeger`.

### Fichiers créés
- `src/main/resources/application-demo.properties` : profil `demo` (`sampling=1.0`, délai simulé 3000 ms).
- `src/main/java/com/affiliateLink/observability/package-info.java` : déclaration du module Spring Modulith `observability`.
- `src/main/java/com/affiliateLink/observability/demo/DemoObservabilityService.java` & `DemoObservabilityController.java` : simulation lente (3s) et rapide isolées dans `@Profile("demo")`.
- `monitoring/prometheus.yml` : configuration du scraping toutes les 5s sur `host.docker.internal:8080/actuator/prometheus`.
- `monitoring/grafana/provisioning/datasources/datasource.yml` & `dashboards/dashboard.yml` : provisioning automatique Grafana.
- `monitoring/grafana/dashboards/affiliatelink-dashboard.json` : dashboard AffiliateLink.
- `monitoring/demo-scenario.ps1` : script reproductible de démonstration.
- `monitoring/README.md` : ce guide.

---

## 6. Requêtes PromQL utilisées dans Grafana

1. **Traffic HTTP (requêtes/sec)** :
   ```promql
   sum(rate(http_server_requests_seconds_count{application="AffiliateLink"}[1m]))
   ```
2. **Latence moyenne (secondes)** :
   ```promql
   sum(rate(http_server_requests_seconds_sum{application="AffiliateLink", uri!~"/actuator.*"}[1m]))
   /
   sum(rate(http_server_requests_seconds_count{application="AffiliateLink", uri!~"/actuator.*"}[1m]))
   ```
3. **Latence P95 (secondes)** *(nécessite les histogrammes activés)* :
   ```promql
   histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket{application="AffiliateLink", uri!~"/actuator.*"}[1m])))
   ```
4. **Taux d'erreurs HTTP (%)** :
   ```promql
   (sum(rate(http_server_requests_seconds_count{application="AffiliateLink", status=~"4..|5.."}[1m]))
   /
   sum(rate(http_server_requests_seconds_count{application="AffiliateLink"}[1m]))) * 100
   ```
5. **CPU Processus JVM (%)** :
   ```promql
   process_cpu_usage{application="AffiliateLink"} * 100
   ```
6. **Mémoire JVM Heap utilisée (octets)** :
   ```promql
   sum(jvm_memory_used_bytes{application="AffiliateLink", area="heap"})
   ```
7. **Nombre total de clics d'affiliation** :
   ```promql
   sum(affiliate_clicks_total{application="AffiliateLink"}) or vector(0)
   ```

---

## 7. Scénario de démonstration étape par étape

1. **Démarrer l'infrastructure** : `docker compose up -d` puis vérifier sur http://localhost:9090/targets que la cible `affiliatelink` passe à **UP** après démarrage de Spring Boot.
2. **Lancer l'application en profil `demo`** :
   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
   ```
3. **Vérifier les endpoints Actuator** :
   ```powershell
   curl.exe http://localhost:8080/actuator/health
   curl.exe http://localhost:8080/actuator/health/liveness
   curl.exe http://localhost:8080/actuator/health/readiness
   curl.exe http://localhost:8080/actuator/prometheus | Select-String "affiliate_clicks|http_server_requests"
   ```
4. **Générer du trafic HTTP et déclencher la requête lente de 3s** :
   - Exécuter `.\monitoring\demo-scenario.ps1` (ou obtenir un JWT via `/api/auth/login`, générer des clics sur `/r/{code}`, puis appeler `GET /api/demo/slow` avec le header `Authorization: Bearer <TOKEN>`).
   - Noter le `traceId` affiché dans la réponse JSON de `/api/demo/slow`.
5. **Observer les métriques dans Grafana** (http://localhost:3000 -> `AffiliateLink — Observability Demo`) :
   - Constater la hausse du trafic HTTP, du compteur `affiliate_clicks_total`, du taux d'erreurs sur les requêtes 401/404, et le pic de **latence P95** autour de 3 secondes.
6. **Identifier l'opération lente dans Jaeger** (http://localhost:16686) :
   - Sélectionner le service `AffiliateLink` (ou coller le `traceId` dans la barre de recherche).
   - Ouvrir la trace de ~3 secondes et constater que le span enfant `demo.slow.operation` (`simulation.type=slow-io`) consomme quasiment toute la durée de la requête.
7. **Corréler les traces et les logs structurés** :
   - Copier le `traceId` depuis Jaeger et le rechercher dans les logs JSON de la console Spring Boot : chaque ligne de log associée (`Début simulation requête lente` / `Fin simulation requête lente`) contient exactement `"traceId":"<id>"` et `"spanId":"<spanId>"`.
8. **Désactiver la simulation et comparer** :
   - Arrêter l'application et la relancer **sans** le profil `demo` (`.\mvnw.cmd spring-boot:run`).
   - Vérifier que `GET /api/demo/slow` n'est plus exposé (`404`), que la latence P95 redescend à quelques millisecondes dans Grafana, et que le sampling revient à `10 %` (`0.1`).
