# Übungen zum Kapitel "180 - Spring Security"

Bisher darf jeder alles: Kunden anlegen, alle Bestellungen lesen, im Namen beliebiger Kunden bestellen. In dieser
Übung sichern Sie die REST-API mit Spring Security ab. Kunden melden sich mit ihrer Telefonnummer an, ein
Administrator verwaltet den Rest.

Die Anfragen zu diesem Kapitel stehen am Ende der Datei `requests.http`.

## a) Starter einbinden

Fügen Sie die Abhängigkeit `spring-boot-starter-security` in die `pom.xml` bzw. `build.gradle` ein.

## b) Neustart - nichts geht mehr

Starten Sie die Anwendung neu und rufen Sie einen Endpunkt auf, z.B. `GET /products`. Sie erhalten jetzt überall den
Status **401 Unauthorized**.

Spring legt in der Default-Konfiguration aber einen Benutzer an, mit dem Sie sich per Basic-Auth anmelden können. Der
Benutzername ist `user`, das Kennwort wird beim Start generiert und im Log ausgegeben.

Tipp: Mit `logging.level.org.springframework.security=DEBUG` sehen Sie im Log, welche Filter eine Anfrage durchläuft
und warum sie abgelehnt wird.

## c) WhoAmIController

Schauen Sie sich die Klasse `pizza.auth.WhoAmIController` an. Jetzt, da Spring Security im Classpath ist, können Sie
die auskommentierten Zeilen wieder aktivieren.

Rufen Sie `GET /me` mit dem Benutzer `user` auf. Wie könnte das leere Array an Authorities befüllt werden, nur über die
Konfiguration der Anwendung?

## d) Eigene Benutzerverwaltung

Implementieren Sie eine eigene Benutzerverwaltung, die folgende Benutzer kennt:

* einen Administrator: Benutzername `admin`, Kennwort `pwd`, Authority `ROLE_ADMIN`
* die Kunden: Benutzername ist `Customer.phoneNumber`, Kennwort ist die Postleitzahl `Customer.address.postalCode`,
  Authority `ROLE_CUSTOMER`

Sie brauchen dafür eine eigene `UserDetailsService`-Implementierung als Bean, z.B. `MyUserDetailsService` im Package
`pizza.auth`. Als Rückgabewert bietet sich die Spring-Security-Klasse `User` an. Kunden ohne Adresse können sich nicht
anmelden.

Das ausgelieferte `UserDetails`-Objekt muss das Kennwort **gehasht** enthalten. Dafür brauchen Sie eine
`PasswordEncoder`-Bean, hier bietet sich der `BCryptPasswordEncoder` von Spring an. Den Hash für `pwd` können Sie z.B.
einmal mit `new BCryptPasswordEncoder().encode("pwd")` erzeugen und als Konstante ablegen.

Melden Sie sich als Administrator und als Kunde an (z.B. `+49 123 456789` mit Kennwort `40302`) und schauen Sie sich
die Ausgabe von `GET /me` an.

## e) Eigene Security-Konfiguration

Erstellen Sie eine eigene Konfiguration mit einer `SecurityFilterChain`-Bean, die

* ohne Anmeldung erlaubt: `GET /me`, `GET /orders/greeting`, den Produktkatalog (`GET /products/**` und
  `GET /web/products/**`), die Startseite mit ihrem CSS sowie `GET /actuator/health/**` und `GET /actuator/info`
* `POST /orders` nur Benutzern mit der Rolle `CUSTOMER` erlaubt
* alle anderen Anfragen nur Benutzern mit der Rolle `ADMIN` erlaubt

Die Benutzer melden sich per Basic-Auth an. Weil die API keine Formulare im Browser bedient, können Sie den
CSRF-Schutz abschalten.

Tipp: Wenn ein öffentlicher Aufruf mit einem Fehler endet, leitet Spring intern auf `/error` weiter. Was liefert ein
unbekannter Pfad, wenn `/error` nicht freigegeben ist?

Jetzt, da bei einer Bestellung ein angemeldeter Kunde dahintersteht: Was kann in den JSON-Bestelldaten weggelassen
werden? Bauen Sie `OrderRestController` und `OrderRequest` entsprechend um.

## f) Tests reparieren

Führen Sie alle Tests aus. Welche scheitern jetzt, und warum?

Reparieren Sie sie und entfernen Sie `@Disabled` an `pizza.auth.SecurityTest`. Der Test prüft Ihre Regeln aus e) von
außen über HTTP.

## g) Bonus: Tests mit MockMvc

Mit den Abhängigkeiten `spring-boot-starter-security-test` und `spring-boot-starter-webmvc-test` (beide im Scope
`test`) können Sie die Absicherung auch mit `MockMvc` testen, ohne einen Server zu starten:

* `@SpringBootTest` und `@AutoConfigureMockMvc` an der Testklasse
* `.with(httpBasic("...", "..."))` meldet einen Benutzer über den echten `UserDetailsService` an
* `@WithMockUser(roles = "ADMIN")` setzt einen Benutzer direkt in den `SecurityContext`, ohne Anmeldung

Schreiben Sie einen Test, der eine Bestellung als Kunde aufgibt und prüft, dass die Bestellung diesem Kunden gehört,
und einen, der sicherstellt, dass ein Administrator keine Bestellung aufgeben darf.
