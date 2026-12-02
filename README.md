# Vault (Struts 1.3 + JSP + Tiles front end, Spring 5 back end)

A small password / URL vault: login, entries (add / edit / delete / view / search), categories,
CSV and plain-text export and import, mobile-friendly pages.

| Part | Technology |
|------|-----------|
| Language | Java 1.8 |
| Front end | Struts 1.3.10 (ActionServlet, Actions, ActionForms), JSP + Struts tags + JSTL, page layouts with Struts Tiles (Tiles 1) |
| Back end | Spring Framework 5.3 (services, `JdbcTemplate`, transactions) + HikariCP |
| Database | H2 file database by default (nothing to install); MySQL 8 by changing 3 settings |
| Build | Maven 3.x |
| Tests | JUnit 5.10 + Spring TestContext |

The vault passwords are stored as plain text (as requested). The **login** password is stored as a salted PBKDF2 hash.

> Struts 1 reached end of life in 2013 and has known security problems. This project is a learning exercise and a
> model for maintaining an existing Struts 1 application. Do not expose it to the internet.

## Run it

You need **JDK 8 or newer** and **Maven 3.x**.

```bash
mvn test            # run the tests
mvn jetty:run       # start the app, then open http://localhost:8080
```

The first visit shows "Create your account". Data is kept in the `data/` folder next to where you start the app.

## Use MySQL instead of H2

1. `mysql -u root -p < docs/mysql-setup.sql`
2. Copy `vault.properties.example` to `vault.properties` (same folder you run Maven from). Edit user and password.
3. Start again with `mvn jetty:run`. The tables are created automatically.

## Deploy to Tomcat 9

`mvn clean package` builds `target/vault.war`. Copy it to Tomcat 9's `webapps` folder (not Tomcat 10: Struts 1 and
Spring 5 use `javax.*`). The address is then `http://localhost:8080/vault/`.

## Where things are

```
src/main/java/com/example/vault/
  web/VaultAction.java        base class of all Actions: finds Spring beans, redirects, messages
  web/action/                 AuthAction, EntryAction, CategoryAction, TransferAction, AccountAction
  web/form/                   LoginForm, SetupForm, EntryForm, ImportForm (Struts form beans)
  web/*Filter.java            login check, CSRF check, security headers
  config/RootConfig.java      the Spring back end (database, services)
  service/ dao/ model/ transfer/   rules, SQL, data classes, CSV/text files
src/main/webapp/WEB-INF/
  web.xml                     servlets, filters, Spring start-up
  struts-config.xml           address -> Action -> form -> page map
  tiles-defs.xml              page layouts
  layout/ pages/ body/        layout tiles, thin page wrappers, page bodies
```
