package se.deved.lektion4.todo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

// Detta är en "response DTO" (Data Transfer Object).
// Den används för att skicka data TILLBAKA till klienten som JSON.
//
// Men varför inte bara returnera Todo-objektet direkt? Flera anledningar:
// 1. Vi vill inte skicka HELA User-objektet (med lösenord!) - bara userId räcker
// 2. Vi vill ha kontroll över exakt vilka fält som skickas i API:et
// 3. Om Todo-klassen ändras (nya fält i DB) ändras inte API:et automatiskt
//
// Detta kallas "API contract separation" - vi håller vårt interna format (Todo)
// separerat från vårt externa API-format (TodoResponse).
@AllArgsConstructor
@Getter
@Setter
public class TodoResponse {
    private final UUID id;
    private String title;
    private Date deadline;
    private boolean completed;
    private UUID userId;  // Vi skickar bara userId, inte hela User-objektet!

    // En "factory method" som konverterar från Todo -> TodoResponse
    // Används såhär: TodoResponse.from(myTodo)
    // Fördelarna med en static factory method:
    // 1. Tydlig och läsbar - man ser direkt att vi konverterar från Todo
    // 2. All konverteringslogik finns på ETT ställe
    // 3. Om vi behöver ändra hur vi konverterar, ändrar vi bara här
    public static TodoResponse from(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDeadline(),
                todo.isCompleted(),
                todo.getUser().getId()  // Hämta bara ID från User, inte hela objektet
        );
    }
}
