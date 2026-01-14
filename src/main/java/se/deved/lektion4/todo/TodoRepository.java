package se.deved.lektion4.todo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.UUID;

// Detta är vår REPOSITORY - det sista lagret i vår tre-lagers arkitektur!
// Repositories ansvar: Prata med databasen och hämta/spara data.
// Tänk på repository som "databasens API" - det är här all databaspratet sker.
//
// @Repository säger till Spring att detta är ett repository (för databas-access).
// Men det coola är att vi bara skriver ett INTERFACE - ingen implementation!
// Spring Data JPA genererar AUTOMATISKT all kod för oss baserat på metodnamnen.
//
// extends JpaRepository<Todo, UUID> ger oss massa färdiga metoder gratis:
// - save() för att spara/uppdatera
// - findById() för att hitta via ID
// - findAll() för att hämta alla
// - deleteById() för att radera
// - existsById() för att kolla om något finns
// <Todo, UUID> betyder: "Detta är ett repository för Todo-entiteter med UUID som ID"
@Repository
public interface TodoRepository extends JpaRepository<Todo, UUID> {

    // DERIVED QUERIES - Spring genererar SQL automatiskt från metodnamnet!
    // Spring läser metodnamnet ord för ord och förstår vad du vill göra:
    // "findBy" = SELECT FROM todo WHERE
    // "Title" = kolumnen title
    // "Containing" = använd LIKE %...%
    // Alltså: SELECT * FROM todo WHERE title LIKE %?%
    // https://www.baeldung.com/spring-data-derived-queries
    List<Todo> findByTitleContaining(String title);

    // "DeadlineBefore" = deadline < ?
    // Spring förstår att Date betyder vi ska jämföra datum!
    List<Todo> findByDeadlineBefore(Date deadline);

    // "And" kombinerar villkor med AND i SQL:en
    // SELECT * FROM todo WHERE title LIKE %?% AND deadline < ?
    List<Todo> findByTitleContainingAndDeadlineBefore(String title, Date deadline);

    // CUSTOM QUERY - Ibland vill man skriva sin egen SQL istället!
    // @Query låter dig skriva egen SQL. "nativeQuery = true" betyder "rå SQL".
    // ?1 är en placeholder för första parametern (title).
    // Denna söker efter EXAKT matchning (inte LIKE) till skillnad från findByTitleContaining.
    // https://www.baeldung.com/spring-data-jpa-query
    @Query(value = "SELECT * FROM todo WHERE title = ?1", nativeQuery = true)
    List<Todo> findByTitleCustom(String title);
}
