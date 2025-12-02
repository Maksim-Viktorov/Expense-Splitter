package group19.getrich.dtos;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import group19.getrich.dtos.MemberDTO;
import group19.getrich.dtos.ExpenseDTO;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TripDTO {
        private Long id;
        private String description;
        private LocalDateTime dateTime;
        private String homeCurrency;
        private String locationCurrency;
        private Long userId;
        private List<MemberDTO> members = new ArrayList<>();
        private List<ExpenseDTO> expenses = new ArrayList<>();
}
