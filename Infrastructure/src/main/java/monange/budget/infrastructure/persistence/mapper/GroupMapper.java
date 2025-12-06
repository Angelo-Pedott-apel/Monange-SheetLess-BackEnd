package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.Group;
import monange.budget.infrastructure.persistence.entity.GroupEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GroupMapper {
    GroupMapper INSTANCE = Mappers.getMapper( GroupMapper.class);

    Group toDomain(GroupEntity groupEntity);
    GroupEntity toEntity(Group group);
}
