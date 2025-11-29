package group19.getrich.repositories;

import group19.getrich.models.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByExpenseId(Long expenseId);

    Optional<Item> findByExpenseIdAndDescription(Long expenseId, String description);
}