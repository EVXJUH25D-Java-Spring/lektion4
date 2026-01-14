package se.deved.lektion4.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// En request DTO för att skapa en ny användare.
// Precis som CreateTodoRequest tar denna emot data från klienten.
//
// Varför en separat klass och inte bara User direkt?
// 1. Vi vill inte att klienten ska kunna skicka ett ID - det genereras automatiskt
// 2. Vi vill inte att klienten ska kunna skicka en lista av todos när de skapar användaren
// 3. Det separerar vårt API (externa format) från våra entities (interna format)
//
// @AllArgsConstructor genererar en konstruktor som tar username och password
// @Getter och @Setter ger oss getters och setters (behövs för JSON-mappning)
@Getter
@Setter
@AllArgsConstructor
public class CreateUserRequest {
    private String username;
    private String password;
}
