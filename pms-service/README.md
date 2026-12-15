# pms-service

Shared Property Management System for every squad (PQ-813). **Skeleton only**: the business design
waits for PQ-804; this code only proves the PMS can be built, deployed and reached.

| Item | Value |
|---|---|
| Stack | Spring Boot 4.2.0, Java 21, Maven; package `com.roomscanner.pms` |
| Port | 9000 |
| Public address | `https://pms.roomscanner.me` (Machine 5, two copies `pms-1`, `pms-2` behind Caddy) |
| Database | none yet (JPA and Flyway come with the design) |

## Endpoints

| Method and path | What |
|---|---|
| `GET /api/v1/status` | `name`, `version`, `instance` (which copy answered), `startedAt` |
| `GET /actuator/health` | `{"status":"UP"}` |
| `GET /v3/api-docs`, `/swagger-ui.html` | OpenAPI contract, for the squads that call the PMS |

## Run locally

```bash
cd pms-service
./mvnw spring-boot:run          # http://localhost:9000/api/v1/status
./mvnw verify                   # tests
```

## Release and deploy

`.github/workflows/pms-service.yml` runs only when `pms-service/**` changes.

| Event | What happens |
|---|---|
| Pull request into `main` | `mvn verify`, Docker build for `linux/arm64` (no push) |
| Tag `pms-v<major>.<minor>.<patch>` | Image `ghcr.io/rmit-squad-9-system-architecture/pms-service:<tag>`, then deploy to Machine 5 through `pps-deploy` |

```bash
git tag pms-v0.1.0 && git push origin pms-v0.1.0
```

Tell the shared channel of the squads before merging into `main` and before pushing a tag: this repository is shared.
