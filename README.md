# Java Web Aufbau – Tag 9: JPA Relationen (2) – @OneToMany & @ManyToMany

Begleitprojekt zum Blogbeitrag
**[Tag 9: JPA Relationen (2): @OneToMany & @ManyToMany](https://www.java-developer.online/tag-9-jpa-relationen-2-onetomany/)**
aus dem Kurs „Java Web Aufbau“ auf java-developer.online.

## Was das Projekt zeigt

| Thema | Wo |
|---|---|
| `@OneToMany` / `@ManyToOne` bidirektional: User → Orders, Helper `addOrder()` / `removeOrder()` | `model/User.java`, `model/Order.java` |
| `@ManyToMany` mit Join Table `student_courses`, Helper `enrollInCourse()` / `dropCourse()` | `model/Student.java`, `model/Course.java` |
| `equals()`/`hashCode()` für Entities in `Set`-Collections | `Student`, `Course` (+ Tests) |
| **Projekt 1 „Pure JPA + Servlet“**: `@Stateless`-EJB + Servlet, HTML von Hand | `service/*Service.java`, `web/*Servlet.java` |
| **Projekt 2/3 „JSF“**: `@Named` + `@RequestScoped` + `@Transactional` statt EJB, Facelets-Seite | `dao/OrderDAO.java`, `controller/OrderController.java`, `index.xhtml` |
| `JOIN FETCH` gegen N+1 und `LazyInitializationException` | alle Lese-Queries |
| Lösung der Mini-Challenge (Course ↔ Tag) inkl. Bonus | `loesungen/` |

Alles steckt in **einem** WAR. Servlet-Variante und JSF-Variante laufen nebeneinander
auf derselben Datenbank, so kannst du beide Ansätze direkt vergleichen.

## Voraussetzungen

- JDK 17 oder neuer (getestet mit JDK 21)
- Maven 3.9+
- Payara Server 6 oder Payara Micro 6 (Jakarta EE 10, getestet mit Payara Micro 6.2024.10)
- **Keine** Datenbank nötig: standardmäßig läuft eine eingebettete H2 im Speicher (siehe unten).
  MySQL wie im Beitrag ist optional.

## Schnellstart

```bash
mvn package                       # baut target/tag09-jpa-relationen.war und führt die Tests aus
```

**Payara Micro (ein Befehl):**

```bash
java -jar payara-micro-6.2024.10.jar --deploy target/tag09-jpa-relationen.war --port 8080 --nocluster
```

Payara Micro gibt es auf Maven Central:
`https://repo1.maven.org/maven2/fish/payara/extras/payara-micro/6.2024.10/payara-micro-6.2024.10.jar`

**Payara Server:** WAR in der Admin-Konsole deployen oder
`asadmin deploy target/tag09-jpa-relationen.war` (bzw. aus NetBeans „Run“).

Dann im Browser:

| URL | Was passiert |
|---|---|
| `http://localhost:8080/tag09-jpa-relationen/` | JSF-Seite aus dem Beitrag (`index.xhtml`): „Test-Daten generieren“ legt User + Profile + Order an, Tabelle „Recent Orders“ |
| `…/orders` | Servlet + EJB: alle User mit ihren Orders (`@OneToMany`), Button legt User mit 3 Orders an, Orders lassen sich entfernen |
| `…/orders?userId=1` | ein User mit Orders, geladen per `LEFT JOIN FETCH` |
| `…/students` | `@ManyToMany`: Testdaten anlegen, beide Seiten der Relation ansehen, Student mit „×“ aus einem Kurs austragen |
| `…/tags.xhtml` | Lösung der Mini-Challenge: Tags zu Kursen zuordnen, suchen, entfernen (vorher unter `/students` Kurse anlegen) |

### Tomcat

Ist in diesem Repository **nicht** enthalten – siehe „Abweichungen vom Blogbeitrag“.

## Datenbank

### Standard: eingebettete H2 (nichts zu installieren)

`config/DemoDataSource.java` definiert per `@DataSourceDefinition` die Datenquelle
`java:app/jdbc/tag09` – eine H2-Datenbank im Speicher. Der H2-Treiber liegt im WAR.
JPA legt die Tabellen beim Deploy an (`drop-and-create`); nach einem Neustart sind die Daten weg.

Der Zusatz `MODE=LEGACY` in der JDBC-URL ist nötig, weil EclipseLink (der JPA-Provider von Payara)
für H2 noch `BIGINT IDENTITY` erzeugt, das H2 2.x sonst ablehnt.

### MySQL wie im Beitrag

1. MySQL starten:
   ```bash
   docker run --name mysql-jpa -e MYSQL_ROOT_PASSWORD=secret \
     -e MYSQL_DATABASE=jpadb -p 3306:3306 -d mysql:8
   ```
2. Im Payara Server Treiber, Pool und JNDI-Resource `jdbc/jpadb` anlegen:
   ```bash
   asadmin add-library mysql-connector-j-8.4.0.jar
   asadmin restart-domain
   asadmin create-jdbc-connection-pool \
     --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource --restype javax.sql.DataSource \
     --property user=root:password=secret:serverName=localhost:portNumber=3306:databaseName=jpadb:useSSL=false:allowPublicKeyRetrieval=true \
     jpadbPool
   asadmin create-jdbc-resource --connectionpoolid jpadbPool jdbc/jpadb
   ```
3. In `src/main/resources/META-INF/persistence.xml` die `jta-data-source` auf `jdbc/jpadb` umstellen
   und `schema-generation` auf `create` (oder `none`, wenn du `sql/mysql-setup.sql` selbst ausführst).

`sql/mysql-setup.sql` enthält das Schema aller Tabellen inklusive der Join Tables
`student_courses` und `course_tags`. Mit MySQL ungetestet – getestet wurde nur der H2-Weg.

## Struktur

```
├── pom.xml
├── sql/mysql-setup.sql                     Schema für MySQL/MariaDB
├── src/main/java/com/fleetdata/
│   ├── model/        User, UserProfile, Order, OrderStatus, Student, Course
│   ├── service/      OrderManagementService, StudentCourseService   (@Stateless EJB – Projekt 1)
│   ├── web/          OrderServlet (/orders), StudentServlet (/students), Page (HTML-Rahmen)
│   ├── dao/          OrderDAO                (@Named @RequestScoped @Transactional – Projekt 2/3)
│   ├── controller/   OrderController         (@Named @SessionScoped für index.xhtml)
│   └── config/       DemoDataSource          (H2 per @DataSourceDefinition)
├── src/main/resources/META-INF/persistence.xml
├── src/main/webapp/
│   ├── index.xhtml                         JSF-Seite aus dem Beitrag
│   ├── resources/css/style.css
│   └── WEB-INF/ web.xml, beans.xml
├── src/test/java/…                         JUnit 5: Helper-Methoden + equals/hashCode
└── loesungen/                              Mini-Challenge (wird mitgebaut und mitdeployt)
    ├── src/main/java/com/fleetdata/loesung/  Tag, TagDAO, TagController
    ├── src/main/webapp/tags.xhtml
    └── src/test/java/…
```

Die Lösung liegt bewusst in einem eigenen Ordner, damit du die Challenge erst selbst probieren kannst.
Das `build-helper-maven-plugin` nimmt ihre Klassen und Tests mit in den Build, die `tags.xhtml`
landet über `webResources` im WAR.

### Zur Mini-Challenge

- `Tag` ist die Owning Side (`@JoinTable course_tags`), die Relation ist **unidirektional**,
  damit `Course` genau wie im Beitrag bleibt. Bidirektional würdest du in `Course` ergänzen:
  `@ManyToMany(mappedBy = "courses") private Set<Tag> tags = new HashSet<>();`
- Doppelte Tags (Bonus): `TagDAO.addTagToCourse()` sucht den Namen ohne Rücksicht auf
  Groß-/Kleinschreibung und verwendet einen vorhandenen Tag wieder; zusätzlich `unique = true` auf `name`.
- `findCoursesByTag()` nutzt `SELECT c FROM Tag t JOIN t.courses c WHERE LOWER(t.name) = LOWER(:name)`.

## Abweichungen vom Blogbeitrag

- **Ein Repository statt drei ZIPs.** Der Beitrag verspricht `Tag9-Pure-JPA-Servlet.zip`,
  `Tag9-JSF-Tomcat.zip` und `Tag9-JSF-Payara.zip`. Hier gibt es stattdessen ein WAR für Payara,
  das Projekt 1 (Servlet + `@Stateless`-EJB) und Projekt 3 (JSF + `@Named`/`@Transactional`, EclipseLink)
  nebeneinander enthält – gleiche Entities, gleiche Datenbank.
- **Keine Tomcat-Variante (Projekt 2).** Tomcat bringt weder JPA noch CDI, JSF oder JTA mit.
  Für `@Transactional` bräuchte es neben Hibernate, Weld und Mojarra auch einen JTA-Transaktionsmanager
  (der Beitrag nennt Atomikos) samt passender Verdrahtung. Diese Variante wurde nicht gebaut,
  weil sie nicht vollständig getestet werden konnte – lieber keine als eine halb funktionierende.
- **JPA-Provider:** EclipseLink (bei Payara eingebaut) statt Hibernate. Tag 8 hatte Hibernate
  in `persistence.xml` eingetragen; das funktioniert auf Payara nur, wenn man Hibernate zusätzlich installiert.
- **Package `com.fleetdata.*`** wie in den Listings dieses Beitrags (Tag 8 nutzte `com.javafleet.*`).
  Die Maven-`groupId` bleibt `com.javafleet`.
- **Java 17** als Mindestversion (`maven.compiler.release`), der Beitrag nennt JDK 21 – läuft mit beiden.
- **`UserProfile`** ist im Beitrag nicht abgedruckt, wird aber von `User` und `OrderDAO` benutzt;
  übernommen aus Tag 8 (gekürzt um `bio`/`phoneNumber`).
- **`index.xhtml`:** `<f:convertDateTime>` braucht für `LocalDateTime` das Attribut
  `type="localDateTime"`, sonst bricht die Seite ab. Außerdem eine Navigationsleiste zu den Servlets.
- **Servlet-Listing:** Der Beitrag injiziert einen `OrderService`, zeigt an anderer Stelle aber
  `OrderManagementService` als `@Stateless`-EJB. Verwendet wird `OrderManagementService` (wie Tag 8).
  Die Servlets nutzen Formulare mit POST + Redirect statt `?action=create` per GET.
- **Order entfernen mit EclipseLink:** `user.removeOrder(order)` aus dem Beitrag setzt
  `order.setUser(null)`. Weil `user_id` `nullable = false` ist, schreibt EclipseLink beim Commit
  zuerst `UPDATE orders SET user_id = NULL` und scheitert an der NOT-NULL-Constraint – auch mit
  zusätzlichem `em.remove(order)`. `OrderManagementService.removeOrder()` entfernt die Order deshalb
  nur aus der Collection und löscht sie mit `em.remove()`. Der Helper selbst bleibt wie im Beitrag
  (und ist per Unit-Test abgesichert).
- **`@ManyToMany`-Demo:** Der Beitrag zeigt nur die Entities `Student`/`Course`. Service, Servlet
  (`/students`) und Testdaten sind ergänzt.
- **Datenbank:** standardmäßig eingebettete H2 statt MySQL (siehe oben), damit die Demo ohne
  externe Datenbank startet.
