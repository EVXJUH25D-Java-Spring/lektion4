package se.deved.lektion4.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import se.deved.lektion4.todo.Todo;

import java.util.List;
import java.util.UUID;

// Detta är vår USER ENTITY - representerar en användare i databasen!
// Precis som Todo är detta en JPA entity som mappar till en databastabell.
//
// @Entity(name = "users") skapar en tabell som heter "users" (inte "user").
// Varför inte bara "user"? Därför att "user" är ett RESERVERAT ORD i många databaser (SQL)!
// Om du försöker skapa en tabell som heter "user" kan du få konstiga fel.
@Entity(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    // Primary key, samma som i Todo - ett random UUID som genereras automatiskt
    @Id
    private final UUID id = UUID.randomUUID();

    // Username och password - inga speciella constraints här (skulle kunna lägga till unique på username!)
    // OBS: I en riktig app skulle du ALDRIG spara lösenord i klartext!
    // Du skulle hasha det med BCrypt eller liknande. Men för lärande räcker detta.
    private String username;
    private String password;

    // Detta är ANDRA SIDAN av relationen från Todo!
    // I Todo har vi @ManyToOne, här har vi @OneToMany - de är motsatser.
    // @OneToMany betyder: "En user kan ha många todos"
    //
    // cascade = CascadeType.ALL betyder: "Om jag sparar/raderar User, gör samma sak med alla todos"
    // T.ex. om du raderar en User raderas automatiskt alla deras todos.
    // Detta är kraftfullt men farligt - var försiktig med cascade!
    //
    // fetch = FetchType.EAGER betyder: "Ladda alla todos direkt när jag hämtar User"
    // Kan bli långsamt om en user har typ 1000 todos! LAZY är ofta bättre för stora listor.
    //
    // @JoinColumn(name = "user_id") säger: "I Todo-tabellen finns en kolumn 'user_id' som pekar hit"
    // Detta är foreign key-kolumnen som kopplar Todo till User.
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private List<Todo> todos;

    // Alternativ relation - ManyToMany skulle betyda att många users kan dela på samma todos
    // Då hade vi behövt en mellanliggande "join table" i databasen.
    // Men vi använder inte det här, så det är utkommenterat.
    // @ManyToMany
    // private List<Todo> todos;

    // Konstruktor för att skapa en ny User
    // todos listan skapas inte här - JPA hanterar det automatiskt när den läser från databasen
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
