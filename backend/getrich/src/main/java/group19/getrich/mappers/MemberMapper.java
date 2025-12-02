package group19.getrich.mappers;

import group19.getrich.models.Member;
import group19.getrich.dtos.MemberDTO;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemberMapper {
    MemberDTO toDTO(Member member);

    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "assignations", ignore = true)
    @Mapping(target = "expenses", ignore = true)
    Member toEntity(MemberDTO memberDTO);
}
