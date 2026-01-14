package se.deved.lektion4.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

// UserRepository - databas-lagret för User!
// Precis som TodoRepository ärver vi från JpaRepository.
// Det ger oss alla CRUD-operationer gratis (save, findById, findAll, delete, etc.)
//
// @Repository markerar detta som ett repository
// extends JpaRepository<User, UUID> betyder:
// - Detta är ett repository för User-entiteter
// - User har UUID som primary key
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // En custom derived query! Spring genererar implementationen automatiskt.
    // "findBy" + "Username" = SELECT * FROM users WHERE username = ?
    //
    // Returnerar Optional<User> eftersom vi kanske inte hittar någon user med det username:t.
    // Optional är bättre än att returnera null - det tvingar dig att hantera "not found"-fallet.
    //
    // Används i TodoService för att hitta vilken user som ska äga en ny todo!
    Optional<User> findByUsername(String username);
}
