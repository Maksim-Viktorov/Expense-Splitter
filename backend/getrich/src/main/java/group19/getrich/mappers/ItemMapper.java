package group19.getrich.mappers;

import group19.getrich.models.Item;
import group19.getrich.dtos.ItemDTO;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { AssignationMapper.class })
public interface ItemMapper {
    ItemDTO toDTO(Item item);

    @Mapping(target = "expense", ignore = true)
    Item toEntity(ItemDTO itemDTO);
}
