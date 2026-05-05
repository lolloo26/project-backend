# project-backend

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/project-backend-1.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- Qute Web ([guide](https://quarkiverse.github.io/quarkiverse-docs/quarkus-qute-web/dev/index.html)): Serves Qute
  templates directly over HTTP.
- Hibernate ORM with Panache ([guide](https://quarkus.io/guides/hibernate-orm-panache)): Simplify your persistence code
  for Hibernate ORM via the active record or the repository pattern
- Agroal - DB connection pool ([guide](https://quarkus.io/guides/datasource)): JDBC Datasources and connection pooling
- RESTEasy Classic Qute ([guide](https://quarkus.io/guides/qute)): Qute Templating integration for RESTEasy Classic
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)

[Related Hibernate with Panache section...](https://quarkus.io/guides/hibernate-orm-panache)

### Qute Web

Qute templates like `some-page.html` served via HTTP automatically by Quarkus from the `src/main/resource/templates/pub`
directory. No controllers needed. Once the quarkus app is started visit the generated page
at http://localhost:8080/some-page?name=World

[Related guide section...](https://docs.quarkiverse.io/quarkus-qute-web/dev/index.html)

### RESTEasy Qute

Create your web page using Quarkus RESTEasy & Qute

[Related guide section...](https://quarkus.io/guides/qute#type-safe-templates)

# Locali

App full-stack con Quarkus per scoprire e recensire locali.

## Requisiti

- Java 17+
- Maven 3.9+
- PostgreSQL in locale sulla porta 5432

## Setup database

Crea un database chiamato `locali` e crea le tabelle necessarie (user, place, category, place_category, photo, review). Poi controlla le credenziali in `src/main/resources/application.properties`:

```properties
quarkus.datasource.username=postgres
quarkus.datasource.password=260706
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/locali
```

Per creare il primo admin, aggiorna manualmente il ruolo nel DB dopo la registrazione:

```sql
UPDATE "user" SET role = 'admin' WHERE username = 'tuo_username';
```
App disponibile su **http://localhost:8080**

## Pagine principali
 
URL | Accesso | Funzione |
`/` | tutti | home con lista locali 
`/registration` | tutti | crea account 
`/login` | tutti | accedi 
`/search?query=...` | tutti | cerca locali per nome 
`/nearby` | tutti | locali in un raggio a scelta
`/reviews/{id}` | tutti | dettaglio locale + recensioni 
`/publish` | loggati | aggiungi un locale 
`/place/edit/{id}` | proprietario o admin | modifica locale 
`/moderate` | solo admin | approva recensioni, gestisci utenti 

## Ruoli

- **user** — assegnato alla registrazione, può creare locali e recensioni
- **admin** — può fare tutto + moderare recensioni e gestire utenti

