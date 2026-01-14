package se.deved.lektion4.todo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

// En annan request DTO, denna gång för att UPPDATERA en todo.
// Skillnaden mot CreateTodoRequest är att här kan vi även skicka completed.
// När man uppdaterar vill man kunna markera en todo som klar!
// Men vi skickar fortfarande inte ID här - det kommer från URL:en (@PathVariable).
// Detta mönstret (separata klasser för create/update) kallas "command pattern"
// och gör det tydligt vad som kan göras i varje operation.
@Getter
@Setter
@AllArgsConstructor
public class UpdateTodoRequest {
    private String title;
    private Date deadline;
    private boolean completed;
}
