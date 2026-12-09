package pizza.order;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Map;

public class OrderRequest {

    // chapter 180 exercise e): the customer is the logged-in user, the phone number is no longer sent

    // exercise b): constraints on the values of the map apply to every single quantity
    @NotEmpty
    public Map<String, @NotNull @Positive Integer> itemQuantities;

    @Override
    public String toString() {
        return "IncomingOrderDto{" +
                "itemQuantities=" + itemQuantities +
                '}';
    }
}
