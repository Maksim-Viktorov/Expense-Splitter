package group19.getrich.Repositories;

import group19.getrich.Models.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findByUserUsername(String username);
}