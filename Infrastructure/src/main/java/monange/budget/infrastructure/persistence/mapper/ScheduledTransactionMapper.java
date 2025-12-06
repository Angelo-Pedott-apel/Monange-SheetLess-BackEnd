package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.ScheduledTransaction;
import monange.budget.infrastructure.persistence.entity.ScheduledTransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ScheduledTransactionMapper {

    ScheduledTransactionEntity toEntity(ScheduledTransaction domain);

    ScheduledTransaction toDomain(ScheduledTransactionEntity entity);

    List<ScheduledTransactionEntity> toEntityList(List<ScheduledTransaction> domainList);

    List<ScheduledTransaction> toDomainList(List<ScheduledTransactionEntity> entityList);
}
