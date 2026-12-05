# Docker and .env

## Start locally
Run from the repository root:
```powershell
.\scripts\create-env.ps1
docker compose config --quiet
docker compose up -d --build
docker compose ps
```
The setup script preserves an existing .env. The generated .env contains random local passwords and is ignored by Git and Docker build context. Commit .env.example only. Compose reads .env for interpolation and explicitly passes each service its own DB_URL, DB_USERNAME and DB_PASSWORD. Spring Boot does not independently parse .env when launched from an IDE: set the same environment variables in the run configuration, or use Compose.

## Containers and ownership
Ten Spring Boot containers retain the existing microservices. They run Java 25 as a non-root runtime user. A local PostgreSQL 17 container hosts ten application databases and ten separate test databases. Each service has its own login and can connect only to its own databases; application containers never receive the bootstrap PostgreSQL password. The shared PostgreSQL instance is a local resource choice, not a shared application schema. Independent instances can replace it later without changing the entity model.

Host ports default to auth 8080, product 8081, order 8082, customer 8083, pricing 8084, cart 8085, inventory 8086, fulfillment 8087, payment 8088, engagement 8089. PostgreSQL is available locally on 5433. Override these values in .env if a host port is occupied. Containers reach each service at http://<service-name>:8080 and PostgreSQL at postgres:5432. Host port values must not be used for container-to-container calls.

PostgreSQL health gates application startup. Flyway initializes each service-owned application schema; Hibernate validates it. No storefront, API gateway, payment integration, event broker or orchestration implementation is introduced by Compose.

## Environment and persistent data
Database roles and databases are created only on the first initialization of a new named volume. Editing .env passwords later does not rotate existing PostgreSQL roles: update those roles deliberately and keep .env in sync. Never delete an existing data volume simply to force configuration changes. Use a distinct Compose project name for an independent environment. Runtime passwords must be configured appropriately for that environment; local defaults are not deployment secrets management.

The existing application properties still support launching from an IDE with DB_URL / DB_USERNAME / DB_PASSWORD. Inside Docker SERVER_PORT overrides each app to 8080; host ports preserve the familiar service addresses. TZ is Asia/Phnom_Penh. JAVA_TOOL_OPTIONS is bounded by each application container's memory limit. All ten services need several GB of RAM; start only postgres and the service you are developing if needed.

## Tests
```powershell
.\scripts\test-docker.ps1
```
This uses an explicitly isolated tostinh-tests Compose project and each service's *_test database, builds the Docker test target, runs Gradle integration tests and saves JUnit XML in .docker-test-results/<service>/. Application images use a different :dev tag from :test images. Test resources are stopped afterwards; their volumes and evidence are preserved. The tests do not use the application databases.

To stop the local application stack while preserving data: docker compose stop

## References
Docker .env interpolation: https://docs.docker.com/compose/how-tos/environment-variables/variable-interpolation/
Startup health conditions: https://docs.docker.com/compose/how-tos/startup-order/

## Recorded verification

56 tests passed across all ten services in Docker with zero failures/errors/skips. Database isolation passed for 10 logins / 20 databases. The non-root product runtime served HTTP 200 after Flyway startup. PostgreSQL image tested: postgres (PostgreSQL) 17.12 (Debian 17.12-1.pgdg13+1). The .env helper generated eleven distinct random passwords and preserved an existing file in an isolated fixture. Test and smoke containers were stopped after verification.
