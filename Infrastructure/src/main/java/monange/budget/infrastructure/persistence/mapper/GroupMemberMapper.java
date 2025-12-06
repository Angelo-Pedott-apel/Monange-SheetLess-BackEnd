package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.GroupMember;
import monange.budget.domain.model.GroupRole;
import monange.budget.infrastructure.persistence.entity.GroupMemberEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GroupMemberMapper {
    GroupMemberMapper INSTANCE = Mappers.getMapper(GroupMemberMapper.class);

    GroupMember toDomain(GroupMemberEntity entity);

    GroupMemberEntity toEntity(GroupMember member);

    @Named("entityRoleToDomain")
    default GroupRole mapRole(GroupMemberEntity.Role entityRole) {
        if (entityRole == null) return null;
        return GroupRole.valueOf(entityRole.name().toUpperCase());
    }

    @Named("domainRoleToEntity")
    default GroupMemberEntity.Role mapRole(GroupRole domainRole) {
        if (domainRole == null) return null;
        return GroupMemberEntity.Role.valueOf(domainRole.name().toLowerCase());
    }
}