package pizza.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pizza.customer.CustomerService;
import pizza.order.OrderRestController;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;

// exercises d) and e): replaces the default configuration and the generated user of Spring Boot
@Configuration
public class WebSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authz -> authz
                        // public: who am I, greeting, product catalogue, start page, health and info
                        .requestMatchers(GET, WhoAmIController.ME_PATH).permitAll()
                        .requestMatchers(GET, OrderRestController.GREETING_PATH).permitAll()
                        .requestMatchers(GET, "/products/**", "/web/products/**").permitAll()
                        .requestMatchers(GET, "/", "/index.html", "/*.css").permitAll()
                        .requestMatchers(GET, "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers(POST, OrderRestController.PLACE_ORDER_PATH).hasRole("CUSTOMER")
                        // first forbid everything, then allow explicitly: the rest is for the admin
                        .anyRequest().hasRole("ADMIN")
                )
                .httpBasic(Customizer.withDefaults())
                // a REST API with Basic-Auth and no forms in the browser; an app with a browser UI keeps CSRF on
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(CustomerService customerService, PasswordEncoder passwordEncoder) {
        return new MyUserDetailsService(customerService, passwordEncoder);
    }
}
