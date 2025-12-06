package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.Audit;
import monange.budget.infrastructure.persistence.entity.AuditEntity;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuditMapper {

    AuditMapper INSTANCE = Mappers.getMapper( AuditMapper.class);

    Audit toDomain(AuditEntity auditEntity);
    AuditEntity toEntity(Audit audit);
}
