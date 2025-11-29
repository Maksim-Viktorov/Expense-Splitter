package group19.getrich.mappers;

import group19.getrich.models.Expense;
import group19.getrich.dtos.ExpenseDTO;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(
    componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.WARN,
    uses = { MemberMapper.class, ItemMapper.class }
)
public interface ExpenseMapper {
    @Mapping(target = "payerId", source = "payer.id")
    ExpenseDTO toDTO(Expense expense);

    @Mapping(target = "payer", ignore = true)
    @Mapping(target = "trip", ignore = true)
    Expense toEntity(ExpenseDTO expenseDTO);
}
