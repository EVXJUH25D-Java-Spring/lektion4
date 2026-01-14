package se.deved.lektion4.todo;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import se.deved.lektion4.user.UserRepository;

import java.util.*;

// Detta är vår SERVICE - det mellersta lagret i vår tre-lagers arkitektur!
// Services ansvar: Business logic, validering, och att koordinera mellan controller och repository.
// Tänk på servicen som "hjärnan" - här ligger all logik och regler för vad som får göras och hur.
//
// @Service är en specialiserad version av @Component som markerar att detta är en service-klass.
// Den säger till Spring att skapa en bean av klassen så den kan injiceras i andra klasser (som TodoController).
//
// @RequiredArgsConstructor gör DI igen! Precis som i controllern.
// Lombok genererar en konstruktor för alla final fält, och Spring injicerar TodoRepository automatiskt.
// Vi har nu en KEDJA av dependencies: Controller -> Service -> Repository
@Service
@RequiredArgsConstructor
public class TodoService {

    // Här INJICERAS TodoRepository - precis som TodoService injicerades i controllern!
    // Service-lagret pratar aldrig direkt med databasen/lagringen, det delegerar till Repository.
    // Detta är "Separation of Concerns" - varje lager har sitt eget ansvar.
    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    // Här är BUSINESS LOGIC! Detta är servicens huvuduppgift.
    // Vi validerar data, tillämpar affärsregler, och koordinerar med repository.
    public Todo createTodo(CreateTodoRequest request) {
        // Validering! Vi kollar att title inte är tom.
        // isBlank() kollar om strängen är tom eller bara innehåller whitespace.
        // Om valideringen misslyckas returnerar vi 400 Bad Request med ett felmeddelande.
        // Map.of() är ett snabbt sätt att skapa en map (blir JSON: {"error": "meddelande"})
        if (request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title may not be blank");
        }

        // Mer validering! Vi kollar att deadline inte är i det förflutna.
        // new Date() ger nuvarande tid. after() kollar om now är EFTER deadline.
        var now = new Date();
        if (now.after(request.getDeadline())) {
            throw new IllegalArgumentException("Deadline is in the past");
        }

        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User does not exist"));

        // Om allt är ok, skapa todo:n och lägg till den i listan.
        // var är "type inference" - Java räknar automatiskt ut att todo är en Todo.
        var todo = new Todo(request.getTitle(), request.getDeadline(), user);
        todoRepository.save(todo);
        return todo;
    }

    // Här delegerar vi bara till repository - ingen business logic behövs för att bara hämta data.
    // Men det är viktigt att controllern INTE pratar direkt med repository - allt går genom service!
    // Det gör att vi kan lägga till regler senare (t.ex. "får bara se egna todos") utan att ändra controllern.
    public Optional<Todo> getTodoById(UUID todoId) {
        return todoRepository.findById(todoId);
    }

    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    public List<Todo> getUserTodos(String username) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist"));

        return user.getTodos();
    }

    public List<Todo> searchTodosByTitle(String title) {
        return todoRepository.findByTitleCustom(title);
        //return todoRepository.findByTitleContaining(title);
    }

    public List<Todo> searchTodosByDeadlineBefore(Date deadline) {
        return todoRepository.findByDeadlineBefore(deadline);
    }

    public List<Todo> searchTodosByTitleAndDeadlineBefore(String title, Date deadline) {
        return todoRepository.findByTitleContainingAndDeadlineBefore(title, deadline);
    }

    public boolean removeTodo(UUID todoId) {
        if (!todoRepository.existsById(todoId)) {
            return false;
        }

        todoRepository.deleteById(todoId);
        return true;
    }

    public Todo updateTodo(UUID todoId, UpdateTodoRequest request) throws TodoNotFoundException {
        // Först måste vi hitta todo:n som ska uppdateras
        var potentialTodo = getTodoById(todoId);
        if (potentialTodo.isEmpty()) {
            throw new TodoNotFoundException("Todo with id '" + todoId + "' could not be found.");
        }

        // Nu har vi todo:n! Hämta ut den från Optional:en
        var todo = potentialTodo.get();

        // Samma validering som i create - title får inte vara tom
        if (request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title may not be blank");
        }

        // Och deadline får inte vara i det förflutna
        var now = new Date();
        if (now.after(request.getDeadline())) {
            throw new IllegalArgumentException("Deadline is in the past");
        }

        todo.setTitle(request.getTitle());
        todo.setDeadline(request.getDeadline());
        todo.setCompleted(request.isCompleted());

        todoRepository.save(todo);
        return todo;
    }
}
