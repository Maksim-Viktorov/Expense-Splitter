package group19.getrich.Repositories;

import group19.getrich.Models.SessionMember;
import group19.getrich.Models.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface SessionMemberRepository extends JpaRepository<SessionMember, Long> {
    Optional<SessionMember> findBySessionAndNickname(Session session, String nickname);
    List<SessionMember> findAllBySessionUserUsername(String username);
    void deleteAllBySession(Session session);
}
