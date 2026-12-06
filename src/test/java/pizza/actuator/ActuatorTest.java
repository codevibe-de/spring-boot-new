package pizza.actuator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

// exercise c): remove @Disabled once the Actuator starter is in the build and the endpoints are exposed
@Disabled
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ActuatorTest {

    @LocalServerPort
    int port;

    RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void databaseIsUp() {
        String body = client.get().uri("/actuator/health/db").retrieve().body(String.class);

        assertThat(body).contains("\"status\":\"UP\"");
    }

    @Test
    void infoShowsTheAppName() {
        String body = client.get().uri("/actuator/info").retrieve().body(String.class);

        assertThat(body).contains("Pizza App");
    }

    @Test
    void loggersEndpointIsExposed() {
        String body = client.get().uri("/actuator/loggers/pizza.order").retrieve().body(String.class);

        assertThat(body).contains("effectiveLevel");
    }
}
