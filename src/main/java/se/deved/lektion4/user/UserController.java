package se.deved.lektion4.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

// User-controllern funkar precis som TodoController!
// Den tar emot HTTP requests och delegerar till UserService.
//
// @RestController gör detta till en REST API controller
// @RequestMapping("/user") betyder alla endpoints börjar med /user
// @RequiredArgsConstructor gör dependency injection för final-fält
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    // UserService injiceras automatiskt av Spring
    private final UserService userService;

    // POST /user - Skapar en ny användare
    // @PostMapping utan argument betyder bara "/user" (från @RequestMapping)
    // @RequestBody läser JSON från requesten och gör om det till ett CreateUserRequest-objekt
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        // Delegera arbetet till service-lagret
        var user = userService.createUser(request);

        // 201 Created betyder "vi skapade en ny resurs"
        // URI.create("/user") säger var den nya resursen finns (borde egentligen vara /user/{id})
        // .build() returnerar inget body - bara statuskod och headers
        return ResponseEntity.created(URI.create("/user")).build();
    }
}
