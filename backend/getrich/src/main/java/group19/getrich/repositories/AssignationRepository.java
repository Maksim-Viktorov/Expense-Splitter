package group19.getrich.repositories;

import group19.getrich.models.Assignation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface AssignationRepository extends JpaRepository<Assignation, Long> {
    // All assignations belonging to items of the given expense
    //List<Assignation> findByExpenseId(Long expenseId);
    List<Assignation> findByItemExpenseId(Long expenseId);
    List<Assignation> findByItemExpenseIdAndMemberId(Long expenseId, Long memberId);
}