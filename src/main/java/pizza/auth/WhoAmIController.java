package pizza.auth;

//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// exercise c): remove the comments once Spring Security is in the build
@RestController
public class WhoAmIController {

    public static final String ME_PATH = "/me";

//    @GetMapping(ME_PATH)
//    public Object getMe(@AuthenticationPrincipal Object principal) {
//        return principal;
//    }
}
