package pizza.delivery;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

/**
 * Bonus d): reports whether the delivery time service answers. Shows up as {@code deliveryTime} in
 * {@code /actuator/health} (bean name without the suffix {@code HealthIndicator}).
 */
@Component
public class DeliveryTimeHealthIndicator implements HealthIndicator {

    private static final String SAMPLE_POSTAL_CODE = "40302";

    private final DeliveryTimeClient deliveryTimeClient;

    public DeliveryTimeHealthIndicator(DeliveryTimeClient deliveryTimeClient) {
        this.deliveryTimeClient = deliveryTimeClient;
    }

    @Override
    public Health health() {
        try {
            int minutes = this.deliveryTimeClient.getDeliveryTimeInMinutes(SAMPLE_POSTAL_CODE);
            return Health.up()
                    .withDetail("postalCode", SAMPLE_POSTAL_CODE)
                    .withDetail("minutes", minutes)
                    .build();
        } catch (RestClientException e) {
            return Health.down(e).build();
        }
    }
}
