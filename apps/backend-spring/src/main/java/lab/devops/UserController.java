package lab.devops;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {
  @GetMapping("/me")
  public Map<String,Object> me(Principal p){
    return Map.of("name", p!=null? p.getName() : "anonymous");
  }
}
