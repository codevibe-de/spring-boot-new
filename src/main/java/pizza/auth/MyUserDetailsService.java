package pizza.auth;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import pizza.customer.Address;
import pizza.customer.Customer;
import pizza.customer.CustomerNotFoundException;
import pizza.customer.CustomerService;

import java.util.List;

// exercise d): the admin and every customer with an address can log in
public class MyUserDetailsService implements UserDetailsService {

    // BCrypt hash of "pwd", created once with new BCryptPasswordEncoder().encode("pwd")
    static final String ADMIN_PASSWORD_HASH = "$2a$12$TNAt7offtGR2STrVOhXngOwo4xv/1TiYbQ2CPCeDWL4B8.qGOZ0py";

    private static final String ADMIN_USERNAME = "admin";

    private final CustomerService customerService;
    private final PasswordEncoder passwordEncoder;

    public MyUserDetailsService(CustomerService customerService, PasswordEncoder passwordEncoder) {
        this.customerService = customerService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (ADMIN_USERNAME.equals(username)) {
            return new User(username, ADMIN_PASSWORD_HASH, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        }
        Customer customer;
        try {
            customer = this.customerService.getCustomerByPhoneNumber(username);
        } catch (CustomerNotFoundException e) {
            throw new UsernameNotFoundException("No customer with phone number " + username, e);
        }
        Address address = customer.getAddress();
        if (address == null || address.getPostalCode() == null) {
            throw new UsernameNotFoundException("Customer " + username + " has no postal code to log in with");
        }
        // the password is the postal code; Spring compares hashes, so it has to be encoded here
        return new User(
                customer.getPhoneNumber(),
                this.passwordEncoder.encode(address.getPostalCode()),
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    }
}
