package monange.budget.infrastructure.persistence.mapper;

import monange.budget.domain.model.PaymentMethod;
import monange.budget.infrastructure.persistence.entity.PaymentMethodEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMethodMapper {

    PaymentMethodEntity toEntity(PaymentMethod domain);

    PaymentMethod toDomain(PaymentMethodEntity entity);
}
