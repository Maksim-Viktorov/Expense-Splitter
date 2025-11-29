package group19.getrich.mappers;

import group19.getrich.models.Trip;
import group19.getrich.dtos.TripDTO;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(
    componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.WARN,
    uses = { MemberMapper.class, ExpenseMapper.class }
)
public interface TripMapper {
    @Mapping(target = "userId", source = "user.id")
    TripDTO toDTO(Trip trip);

    @Mapping(target = "user", ignore = true)
    Trip toEntity(TripDTO tripDTO);
}
