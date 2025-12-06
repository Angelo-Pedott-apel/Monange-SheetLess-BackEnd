package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.Transaction;
import monange.budget.infrastructure.persistence.entity.TransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TransactionMapper {

    TransactionEntity toEntity(Transaction domain);

    Transaction toDomain(TransactionEntity entity);

    List<TransactionEntity> toEntityList(List<Transaction> domainList);

    List<Transaction> toDomainList(List<TransactionEntity> entityList);
}
