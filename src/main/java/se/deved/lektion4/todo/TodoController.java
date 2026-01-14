package se.deved.lektion4.todo;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.text.ParseException;
import java.util.*;

// Detta är vår CONTROLLER - det första lagret i vår arkitektur!
// Controllers ansvar: Ta emot HTTP requests, kalla på service-lagret, och returnera HTTP responses.
// Tänk på controllern som en "receptionist" - den tar emot förfrågningar och delegerar arbetet vidare.
//
// @RestController säger till Spring att detta är en REST API controller.
// Den gör två saker: 1) Skapar en bean av klassen, 2) Gör så att alla metoder returnerar JSON automatiskt.
//
// @RequestMapping("/todo") säger att alla endpoints i denna controller börjar med /todo
// Så @GetMapping("/all") blir faktiskt GET /todo/all
//
// @RequiredArgsConstructor är Lomboks sätt att göra DEPENDENCY INJECTION!
// Den genererar en konstruktor som tar emot alla "final" fält som parametrar.
// Spring ser konstruktorn och injicerar automatiskt TodoService när den skapar TodoController.
// Detta är "Constructor Injection" - det bästa sättet att göra DI!
@RestController
@RequestMapping("/todo")
@RequiredArgsConstructor
public class TodoController {

    // Vi DEKLARERAR att vi behöver en TodoService, men vi skapar den inte själva!
    // final betyder att den måste sättas via konstruktorn (som Lombok genererar).
    // Spring kommer att INJICERA en TodoService här automatiskt tack vare @RequiredArgsConstructor.
    // Detta är "Inversion of Control" - vi säger VAD vi behöver, inte HUR vi får det.
    private final TodoService todoService;

    // POST /todo - Skapar en ny todo
    // @PostMapping betyder att detta är en POST endpoint (för att skapa nya resurser)
    // @RequestBody gör att Spring automatiskt läser JSON från requesten och skapar ett CreateTodoRequest-objekt
    // ResponseEntity<?> betyder att vi kan returnera olika typer i bodyn (Todo vid success, error map vid fel)
    @PostMapping
    public ResponseEntity<?> createTodo(@RequestBody CreateTodoRequest request) {
        try {
            // Här delegerar vi allt jobb till Service-lagret! Det är INTE controllers ansvar att validera eller spara.
            // Controllern är bara en "tunnel" mellan HTTP-världen och vår business logic.
            var todo = todoService.createTodo(request);
            // 201 Created är rätt statuskod när vi skapar en ny resurs
            return ResponseEntity.created(URI.create("/todo")).body(TodoResponse.from(todo));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", exception.getMessage()));
        } catch (Exception exception) {
            exception.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Unexpected error, try again later"));
        }
    }

    // GET /todo/all - Hämtar alla todos
    // Här behöver vi inte ResponseEntity eftersom vi alltid lyckas (returnerar tom lista om inga todos finns)
    // Spring wraps automatiskt List<Todo> i ett 200 OK response
    @GetMapping("/all")
    public List<TodoResponse> getAllTodos() {
        return todoService.getAllTodos().stream().map(TodoResponse::from).toList();
    }

    @GetMapping("/self/{username}")
    public List<TodoResponse> getUserTodos(@PathVariable String username) {
        return todoService.getUserTodos(username).stream().map(TodoResponse::from).toList();
    }

    @GetMapping("/search")
    public List<TodoResponse> searchTodosByTitle(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String deadline
    ) {
        Date utilDate = null;
        if (deadline != null) {
            try {
                utilDate = Todo.DATE_FORMAT.parse(deadline);
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }

        if (title != null && deadline != null) {
            return todoService.searchTodosByTitleAndDeadlineBefore(title, utilDate).stream().map(TodoResponse::from).toList();
        }

        if (title != null) {
            return todoService.searchTodosByTitle(title).stream().map(TodoResponse::from).toList();
        }

        if (deadline != null) {
            return todoService.searchTodosByDeadlineBefore(utilDate).stream().map(TodoResponse::from).toList();
        }

        return todoService.getAllTodos().stream().map(TodoResponse::from).toList();
    }

    // GET /todo/{todoId} - Hämtar en specifik todo baserat på ID
    // @PathVariable betyder att {todoId} från URL:en blir en parameter till vår metod
    // T.ex. GET /todo/123e4567-e89b-12d3-a456-426614174000 -> todoId får värdet 123e4567-...
    @GetMapping("/{todoId}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable UUID todoId) {
        // Service returnerar Optional<Todo> - vi måste hantera om den finns eller inte
        // .map() körs bara om Optional HAR ett värde -> då returnerar vi 200 OK med todo:n
        // .orElse() körs om Optional är tom -> då returnerar vi 404 Not Found
        return todoService.getTodoById(todoId)
                .map(TodoResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /todo/{todoId} - Raderar en specifik todo
    @DeleteMapping("/{todoId}")
    public ResponseEntity<?> deleteTodoById(@PathVariable UUID todoId) {
        var result = todoService.removeTodo(todoId);
        if (!result) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // PUT /todo/{todoId} - Uppdaterar en hel todo
    // Här kombinerar vi både ID från URL:en och ny data från body:n
    @PutMapping("/{todoId}")
    public ResponseEntity<?> updateTodoById(
            @PathVariable UUID todoId,
            @RequestBody UpdateTodoRequest request
    ) {
        try {
            var todo = todoService.updateTodo(todoId, request);
            // Returnera den uppdaterade todo:n med status 200 OK
            return ResponseEntity.ok(TodoResponse.from(todo));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", exception.getMessage()));
        } catch (TodoNotFoundException exception) {
            return ResponseEntity.notFound().build();
        } catch (Exception exception) {
            exception.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Unexpected error, try again later"));
        }
    }
}
