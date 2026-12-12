# Deal Management

A Java 21 / Spring Boot 3 multi-module Maven application for customer and deal
management, with a SQLite database and separate relationship-manager and
credit-officer portals.

## Modules

- `deal-domain` — customer, deal, user, role, and lifecycle models.
- `deal-service` — customer operations and deal lifecycle rules.
- `deal-web` — Spring MVC portals, secured API, SQLite/JPA persistence, and app entry point.

## Run locally

```bash
mvn clean verify
mvn -pl deal-web -am spring-boot:run
```

The database is created at `deal-management.db` in the current working
directory. Set `SPRING_DATASOURCE_URL` to use another SQLite file. Schema
updates are managed with Hibernate `ddl-auto=update`.

Seeded local-only accounts:

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Relationship manager | `rm` | `rm123` |
| Credit officer | `credit` | `credit123` |

Change these development credentials and configure production secrets before
deploying. The administrator manages users at `/admin/users`. Relationship
managers use `/portal/relationship-manager`; credit officers use
`/portal/credit-officer`.

The authenticated JSON API includes `GET`/`POST /api/customers`,
`GET`/`POST /api/deals`, `POST /api/deals/{id}/submit`,
`POST /api/deals/{id}/review`, and `POST /api/deals/{id}/decision`. The deal
lifecycle is `DRAFT -> SUBMITTED -> UNDER_REVIEW -> APPROVED|REJECTED`;
approved and rejected deals are terminal.
