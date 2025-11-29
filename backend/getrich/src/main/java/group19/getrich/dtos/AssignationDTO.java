package group19.getrich.dtos;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignationDTO {
        private Long id;
        private Long memberId;
        private Long itemId;
        private Integer quantity;
}
