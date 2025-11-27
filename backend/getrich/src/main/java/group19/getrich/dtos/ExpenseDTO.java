package group19.getrich.dtos;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseDTO {
        private Long id;
        private LocalDateTime dateTime;
        private BigDecimal totalAmount;
        private String receiptUrl;
        private Boolean equalSplit;
        private String description;
        private Long payerId;
        private List<ItemDTO> items = new ArrayList<>();
}
