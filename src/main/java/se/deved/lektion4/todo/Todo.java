package se.deved.lektion4.todo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import se.deved.lektion4.user.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

// Detta är vår TODO ENTITY - representerar en todo i databasen!
// En entity är en Java-klass som mappar direkt till en databastabell.
// Varje Todo-objekt = en rad i databasen.
//
// @Entity säger till JPA "detta är en databastabell".
// JPA skapar automatiskt en tabell som heter "todo" (klassnamnet i lowercase).
// Om du vill ha ett annat namn kan du skriva @Entity(name = "todos").
//
// @Getter och @Setter från Lombok genererar getters/setters för alla fält.
// Utan Lombok hade vi behövt skriva 10+ rader kod för varje fält!
//
// @NoArgsConstructor genererar en tom konstruktor: new Todo()
// JPA KRÄVER en no-args constructor för att kunna skapa objekt när den läser från databasen.
// Utan den får du ett fel när du startar appen!
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Todo {

    // En konstant för datumformatering. public static final = konstant som delas av alla Todo-objekt.
    // Vi använder den för att parsa datum från strängar (t.ex. "2025-12-31")
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    // @Id säger "detta fält är PRIMARY KEY i databasen"
    // UUID = Universally Unique Identifier - ett 128-bitars random ID typ: 550e8400-e29b-41d4-a716-446655440000
    // final + direkt tilldelning = ID:t skapas DIREKT när objektet skapas och kan aldrig ändras
    // Varför UUID istället för auto-increment Long? UUID:s kan genereras överallt utan kollisioner!
    @Id
    private final UUID id = UUID.randomUUID();

    // @Column(unique = true) säger "denna kolumn måste vara UNIK i databasen"
    // Två todos kan inte ha samma title! Om du försöker spara en duplicate får du ett fel.
    @Column(unique = true)
    private String title;

    // @Column(nullable = false) säger "denna kolumn får INTE vara null"
    // Databasen kommer att kräva att deadline alltid har ett värde.
    @Column(nullable = false)
    private Date deadline;

    // Utan @Column använder JPA default settings (nullable = true, inte unique)
    // boolean får automatiskt kolumnnamnet "completed" i databasen
    private boolean completed;

    // Detta är en RELATION mellan Todo och User!
    // @ManyToOne betyder: "Många todos kan tillhöra EN user"
    // En user kan ha flera todos, men en todo tillhör bara en user.
    //
    // fetch = FetchType.EAGER betyder: "Hämta User direkt när du hämtar Todo"
    // LAZY skulle vara: "Hämta User bara när man faktiskt använder getUser()"
    // EAGER är enklare men kan bli långsamt om man har många relationer.
    //
    // I databasen skapas en foreign key kolumn "user_id" som pekar på User-tabellen.
    @ManyToOne(fetch = FetchType.EAGER)
    private User user;

    // Detta är utkommenterat, men visar en annan typ av relation:
    // @ManyToMany betyder: "Många todos kan ha många users, och vice versa"
    // Skulle kräva en "join table" i databasen för att hålla kopplingarna.
    // @ManyToMany
    // private List<User> users;

    // Vår egen konstruktor för att skapa en ny Todo med värden.
    // completed sätts automatiskt till false (nya todos är inte klara).
    // id sätts automatiskt via field initialization ovan.
    public Todo(String title, Date deadline, User user) {
        this.completed = false;
        this.title = title;
        this.deadline = deadline;
        this.user = user;
    }
}
