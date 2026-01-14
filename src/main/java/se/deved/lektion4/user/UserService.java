package se.deved.lektion4.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// UserService - business logic för User!
// Precis som TodoService är detta mellanlagret mellan controller och repository.
//
// @Service säger att detta är ett service-lager
// @RequiredArgsConstructor gör dependency injection
@Service
@RequiredArgsConstructor
public class UserService {

    // UserRepository injiceras automatiskt
    private final UserRepository userRepository;

    // Skapar en ny användare - väldigt enkel just nu!
    // I en riktig app skulle du här:
    // 1. Validera att username inte redan finns
    // 2. Validera att lösenordet är starkt nog
    // 3. Hasha lösenordet med BCrypt (ALDRIG spara klartext!)
    // 4. Kanske skicka ett verifieringsmail
    //
    // Men för lärande håller vi det enkelt - vi skapar bara användaren och sparar.
    public User createUser(CreateUserRequest request) {
        // Skapa ett nytt User-objekt
        var user = new User(request.getUsername(), request.getPassword());

        // Spara till databasen och returnera (save returnerar det sparade objektet)
        return userRepository.save(user);
    }
}
