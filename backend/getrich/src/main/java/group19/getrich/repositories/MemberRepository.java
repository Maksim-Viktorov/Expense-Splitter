package group19.getrich.repositories;

import group19.getrich.models.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByTripId(Long tripId);
    Optional<Member> findByTripIdAndNickname(Long tripId, String nickname);
}