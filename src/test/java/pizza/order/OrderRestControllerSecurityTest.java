package pizza.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// chapter 180 bonus g): security with MockMvc, without starting a server
@SpringBootTest
@AutoConfigureMockMvc
class OrderRestControllerSecurityTest {

    static final String ORDER_JSON = """
            { "itemQuantities": { "P-11": 1 } }
            """;

    @Autowired
    MockMvc mockMvc;

    @Test
    void customerPlacesAnOrderForHimself() throws Exception {
        // httpBasic() goes through the real UserDetailsService and PasswordEncoder
        mockMvc.perform(post(OrderRestController.PLACE_ORDER_PATH)
                        .with(httpBasic("+49 123 456789", "40302"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phoneNumber", is("+49 123 456789")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminMustNotPlaceOrders() throws Exception {
        // @WithMockUser puts the user straight into the SecurityContext, there is no login
        mockMvc.perform(post(OrderRestController.PLACE_ORDER_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ORDER_JSON))
                .andExpect(status().isForbidden());
    }
}
