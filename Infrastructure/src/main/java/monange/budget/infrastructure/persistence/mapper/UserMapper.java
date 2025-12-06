package monange.budget.infrastructure.persistence.mapper;


import monange.budget.domain.model.User;
import monange.budget.infrastructure.persistence.entity.UserEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper( UserMapper.class);

    User toDomain(UserEntity userEntity);
    UserEntity toEntity(User user);
}
