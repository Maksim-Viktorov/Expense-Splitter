package group19.getrich.dtos;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemDTO {
        private Long id;
        private String description;
        private BigDecimal price;
        private Integer quantity;
        private List<AssignationDTO> assignations = new ArrayList<>();
}
