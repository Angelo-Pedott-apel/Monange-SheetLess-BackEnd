package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.Category;
import monange.budget.infrastructure.persistence.entity.CategoryEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;



@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {

    CategoryMapper INSTANCE = Mappers.getMapper( CategoryMapper.class);


    Category toDomain(CategoryEntity categoryEntity);


    CategoryEntity toEntity(Category category);
}
