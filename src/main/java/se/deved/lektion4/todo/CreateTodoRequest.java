package se.deved.lektion4.todo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

// Detta är en "request DTO" (Data Transfer Object).
// Den används för att ta emot data från klienten när de vill skapa en ny Todo.
// Vi har en separat klass för request, eftersom klienten inte ska kunna skicka
// ett ID eller completed-status när de SKAPAR en todo - det genereras automatiskt.
// @AllArgsConstructor genererar en konstruktor som tar emot ALLA fält som parametrar.
// Det gör det enkelt att skapa objekt: new CreateTodoRequest("title", deadline)
@Getter
@Setter
@AllArgsConstructor
public class CreateTodoRequest {
    private String title;
    private Date deadline;
    private String username;
}
