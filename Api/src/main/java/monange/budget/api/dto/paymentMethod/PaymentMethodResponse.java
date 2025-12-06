package monange.budget.api.dto.paymentMethod;

import lombok.*;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.domain.model.PaymentMethodType;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodResponse {

    private UUID id;
    private UUID groupId;
    private UUID ownerUserId;
    private PaymentMethodType type;
    private String name;
    private String currency;
    private Integer closingDay;
    private Integer dueDay;
    private Instant createdAt;
    private Instant updatedAt;

    public static PaymentMethodResponse fromDomain(PaymentMethod paymentMethod) {
        return PaymentMethodResponse.builder()
                .id(paymentMethod.getId())
                .groupId(paymentMethod.getGroupId())
                .ownerUserId(paymentMethod.getOwnerUserId())
                .type(paymentMethod.getType())
                .name(paymentMethod.getName())
                .currency(paymentMethod.getCurrency())
                .closingDay(paymentMethod.getClosingDay())
                .dueDay(paymentMethod.getDueDay())
                .createdAt(paymentMethod.getCreatedAt())
                .updatedAt(paymentMethod.getUpdatedAt())
                .build();
    }
}