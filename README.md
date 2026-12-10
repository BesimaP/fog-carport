# Fog Carport

Webshop til Fog, hvor kunden bestiller en carport med fladt tag i egne mål og får en stykliste og en SVG-tegning. Eksamensprojekt på datamatiker, 2. semester, EK Lyngby.

Kunden vælger mål (og evt. redskabsrum) og sender en forespørgsel. Sælgeren ser forespørgslen med stykliste, kostpris og tegning, retter evt. mål og salgspris og sender et tilbud. Kunden accepterer og betaler tilbuddet (test-betaling), og først derefter kan kunden se styklisten.

## Teknologier

- Java 21
- Javalin 7 og Thymeleaf
- PostgreSQL med HikariCP og JDBC (mappers)
- BCrypt (jbcrypt) til kodeord
- JUnit 5 til tests
- Maven

## Kom i gang lokalt

1. Opret en database i PostgreSQL, der hedder `carport` (bruger `postgres`, kode `postgres`).
2. Kør `docs/database/schema_postgres.sql` i pgAdmin. Den opretter tabellerne og statusserne.
3. Kør `docs/database/data_postgres.sql`. Den indsætter materialer og en sælger.
4. Kør `Main` i IntelliJ.
5. Åbn http://localhost:7070

## Log ind (kun lokalt)

| Rolle | E-mail | Kode |
|---|---|---|
| Sælger | admin@fog.dk | test1234 |

En kunde bliver oprettet, når man bestiller en carport på forsiden.

## Tests

Integrationstestene bruger schemaet `test` i databasen `carport`. Testene opretter selv tabellerne og testdata, så man skal bare køre:

```
mvn verify
```

## Deploy

På Digital Ocean læser `ConnectionPool` databasens oplysninger fra miljøvariabler, når `DEPLOYED` er sat:

- `DEPLOYED`
- `JDBC_USER`
- `JDBC_PASSWORD`
- `JDBC_CONNECTION_STRING`
- `JDBC_DB`

Mails sendes med SendGrid. De tre variabler skal også sættes:

- `SENDGRID_API_KEY`
- `MAIL_FROM`
- `BASE_URL` (adressen på jeres egen side, uden / til sidst)

`schema_postgres.sql` starter med `DROP TABLE`, så den må kun køres én gang på den rigtige database. Sælgeren skal have en anden kode end test1234.

## Diagrammer

- [Domænemodel](docs/diagrams/domain-model.png)
- [ERD](docs/diagrams/erd.png)
- [Navigationsdiagram](docs/diagrams/navigation-diagram.png)
- [AS-IS-aktivitetsdiagram](docs/diagrams/as-is-activity.png)
- [TO-BE-aktivitetsdiagram](docs/diagrams/to-be-activity.png)

Diagrammerne er lavet i PlantUML. Kildefilerne (`.puml`) ligger i samme mappe.

## Gruppen

| Navn | GitHub |
|---|---|
| Besima | [BesimaP](https://github.com/BesimaP) |
| Louise | [louiseas](https://github.com/louiseas) |
| Daud | [daud0095](https://github.com/daud0095) |
| Feyzullah | [Feyzullahgoctr](https://github.com/Feyzullahgoctr) |