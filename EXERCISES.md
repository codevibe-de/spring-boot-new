# Übungen zum Kapitel "160 - Profile, Logging, Actuator"

Die Pizza-App läuft bisher überall gleich: dieselbe Lieferzeit, dieselben Log-Ausgaben, und von außen sieht man nicht,
ob sie gesund ist. In dieser Übung bekommt sie ein Profil für die Entwicklung, ordentliches Logging statt
`System.out` und mit dem Actuator Endpunkte für den Betrieb.

Probieren Sie jeden Schritt mit den Anfragen in `requests.http` aus, die Anfragen zu diesem Kapitel stehen unten in der
Datei. Die Tests unter `src/test/java` müssen nach jedem Schritt grün bleiben.

Vorbereitet sind der Test `pizza.actuator.ActuatorTest` (noch mit `@Disabled`) und die Anfragen in `requests.http`.
Ein Profil kennt das Projekt schon: `h2server` aus Kapitel 115 (`application-h2server.properties`).

## a) Ein Profil `dev`

* Legen Sie `src/main/resources/application-dev.properties` an. Setzen Sie dort die Lieferzeit
  `app.order.delivery-time-in-minutes` auf 5 Minuten und schalten Sie die SQL-Ausgabe ab
  (`spring.jpa.show-sql=false`).
* Starten Sie die Anwendung mit dem Profil `dev`: in IntelliJ in der Run-Konfiguration unter „Active profiles“, auf der
  Kommandozeile mit `--spring.profiles.active=dev`.
* Prüfen Sie im Log, welches Profil aktiv ist und welche Lieferzeit die Ausgabe `Using configuration: ...` zeigt.
* Wie aktivieren Sie `dev` und `h2server` gleichzeitig? Was gilt, wenn beide Profile dieselbe Property setzen?

## b) Logging statt `System.out`

Der `OrderService` hat schon einen Logger `log` (SLF4J), schreibt aber an zwei Stellen noch mit `System.out`.

* Ersetzen Sie in `dumpConfiguration()` die Ausgabe durch `log.info(...)`. Nutzen Sie Platzhalter `{}` statt
  String-Verkettung.
* Ersetzen Sie die Ausgabe zum Rabatt in `placeOrder()` durch `log.debug(...)`.
* Setzen Sie im Profil `dev` das Log-Level für das Paket `pizza` auf `DEBUG` (`logging.level.pizza=DEBUG`). Bestellen
  Sie einmal mit und einmal ohne `dev`: Wann erscheint die Rabatt-Zeile?
* Optional: Schreiben Sie das Log im Profil `dev` zusätzlich in eine Datei (`logging.file.name=logs/pizza-app.log`).

## c) Actuator

* Ergänzen Sie in der `pom.xml` (bzw. `build.gradle`) den Starter `spring-boot-starter-actuator`.
* Rufen Sie `/actuator/health` auf. Was sehen Sie, und was sehen Sie nach
  `management.endpoint.health.show-details=always` in `application.properties`?
* Über HTTP ist ohne weitere Konfiguration nur `health` erreichbar. Schalten Sie zusätzlich `info` und `loggers` frei
  (`management.endpoints.web.exposure.include=...`).
* Füllen Sie `/actuator/info`: Mit `management.info.env.enabled=true` erscheinen alle Properties unter `info.*`, etwa
  `info.app.name=Pizza App` und `info.app.description`.
* Ändern Sie das Log-Level zur Laufzeit: Fragen Sie `/actuator/loggers/pizza.order` ab, setzen Sie es per `POST` auf
  `DEBUG` und bestellen Sie. Die Rabatt-Zeile erscheint jetzt ohne Neustart und ohne Profil `dev`.
* Entfernen Sie `@Disabled` aus `ActuatorTest`; die Tests müssen grün sein.

> **Hinweis:** Geben Sie im echten Betrieb nicht einfach alle Endpunkte frei (`*`). `env`, `configprops` oder
> `heapdump` verraten Interna wie Passwörter und gehören höchstens hinter Spring Security.

## d) Bonus: Ein eigener HealthIndicator

Ob der Lieferzeit-Dienst aus Kapitel 150 erreichbar ist, interessiert den Betrieb auch.

* Legen Sie `pizza.delivery.DeliveryTimeHealthIndicator` an: eine `@Component`, die
  `org.springframework.boot.health.contributor.HealthIndicator` implementiert. `health()` fragt über den
  `DeliveryTimeClient` die Lieferzeit für die Postleitzahl `40302` ab und meldet `Health.up()` mit der Lieferzeit als
  Detail, bei einer `RestClientException` `Health.down(e)`.
* Rufen Sie `/actuator/health` einmal mit und einmal ohne laufenden Lieferzeit-Dienst auf
  (`java src/services/java/DeliveryTimeService.java`). Unter welchem Namen erscheint Ihr Indikator, und welchen
  HTTP-Status hat die Antwort, wenn der Dienst fehlt?
