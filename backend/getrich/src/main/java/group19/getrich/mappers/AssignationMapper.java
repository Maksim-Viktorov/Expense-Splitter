package group19.getrich.mappers;

import group19.getrich.models.Assignation;
import group19.getrich.dtos.AssignationDTO;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.WARN)
public interface AssignationMapper {
    @Mapping(target = "memberId", source = "assignation.member.id")
    @Mapping(target = "itemId", source = "assignation.item.id")
    AssignationDTO toDTO(Assignation assignation);

    @Mapping(target = "member", ignore = true)
    @Mapping(target = "item", ignore = true)
    Assignation toEntity(AssignationDTO assignationDTO);
}
