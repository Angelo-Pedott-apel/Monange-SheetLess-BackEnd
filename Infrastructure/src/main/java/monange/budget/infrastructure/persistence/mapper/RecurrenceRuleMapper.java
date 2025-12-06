package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.RecurrenceRule;
import monange.budget.infrastructure.persistence.entity.RecurrenceRuleEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RecurrenceRuleMapper {

    RecurrenceRuleEntity toEntity(RecurrenceRule domain);

    RecurrenceRule toDomain(RecurrenceRuleEntity entity);

    List<RecurrenceRuleEntity> toEntityList(List<RecurrenceRule> domainList);

    List<RecurrenceRule> toDomainList(List<RecurrenceRuleEntity> entityList);
}
