package pizza.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

// exercise f): remove @Disabled once your own user management (d) and security configuration (e) are in place
@Disabled
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityTest {

    static final String ORDER_JSON = """
            { "itemQuantities": { "P-11": 1 } }
            """;

    @LocalServerPort
    int port;

    RestClient client;

    @BeforeEach
    void setUp() {
        client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void productsAndGreetingArePublic() {
        assertThat(status(client.get().uri("/products"))).isEqualTo(HttpStatus.OK);
        assertThat(status(client.get().uri("/orders/greeting"))).isEqualTo(HttpStatus.OK);
    }

    @Test
    void customersNeedALogin() {
        assertThat(status(client.get().uri("/customers"))).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void customersAreForTheAdminOnly() {
        assertThat(status(client.get().uri("/customers").headers(h -> h.setBasicAuth("+49 123 456789", "40302"))))
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(status(client.get().uri("/customers").headers(h -> h.setBasicAuth("admin", "pwd"))))
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThat(status(client.get().uri("/customers").headers(h -> h.setBasicAuth("admin", "wrong"))))
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void meShowsTheLoggedInCustomer() {
        String body = client.get().uri("/me")
                .headers(h -> h.setBasicAuth("+49 123 456789", "40302"))
                .retrieve().body(String.class);

        assertThat(body).contains("+49 123 456789").contains("ROLE_CUSTOMER");
    }

    @Test
    void onlyCustomersPlaceOrders() {
        assertThat(status(postOrder().headers(h -> h.setBasicAuth("+49 123 456789", "40302"))))
                .isEqualTo(HttpStatus.CREATED);
        assertThat(status(postOrder().headers(h -> h.setBasicAuth("admin", "pwd"))))
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(status(postOrder())).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private RestClient.RequestBodySpec postOrder() {
        return client.post().uri("/orders").contentType(MediaType.APPLICATION_JSON).body(ORDER_JSON);
    }

    private static HttpStatusCode status(RestClient.RequestHeadersSpec<?> request) {
        return request.exchange((req, res) -> res.getStatusCode());
    }
}
