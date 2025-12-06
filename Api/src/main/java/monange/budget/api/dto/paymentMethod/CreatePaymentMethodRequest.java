package monange.budget.api.dto.paymentMethod;

import jakarta.validation.constraints.*;
import lombok.*;
import monange.budget.domain.model.PaymentMethodType;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentMethodRequest {

    @NotNull(message = "Group ID is required")
    private UUID groupId;

    @NotNull(message = "Payment method type is required")
    private PaymentMethodType type;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be exactly 3 characters (e.g., USD, BRL)")
    private String currency;

    @Min(value = 1, message = "Closing day must be between 1 and 31")
    @Max(value = 31, message = "Closing day must be between 1 and 31")
    private Integer closingDay;

    @Min(value = 1, message = "Due day must be between 1 and 31")
    @Max(value = 31, message = "Due day must be between 1 and 31")
    private Integer dueDay;
}