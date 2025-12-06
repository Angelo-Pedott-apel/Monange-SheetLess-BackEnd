package monange.budget.api.dto.paymentMethod;

import lombok.*;
import monange.budget.domain.model.PaymentMethod;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodListResponse {

    private List<PaymentMethodResponse> paymentMethods;

    public static PaymentMethodListResponse fromDomain(List<PaymentMethod> paymentMethods) {
        List<PaymentMethodResponse> responses = paymentMethods.stream()
                .map(PaymentMethodResponse::fromDomain)
                .collect(Collectors.toList());

        return PaymentMethodListResponse.builder()
                .paymentMethods(responses)
                .build();
    }
}