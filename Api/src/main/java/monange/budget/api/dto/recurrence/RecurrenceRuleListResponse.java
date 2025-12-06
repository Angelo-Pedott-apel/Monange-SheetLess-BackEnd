package monange.budget.api.dto.recurrence;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecurrenceRuleListResponse {

    private List<RecurrenceRuleResponse> recurrenceRules;

    public static RecurrenceRuleListResponse fromDomain(List<monange.budget.domain.model.RecurrenceRule> domainList) {
        return RecurrenceRuleListResponse.builder()
                .recurrenceRules(domainList.stream()
                        .map(RecurrenceRuleResponse::fromDomain)
                        .toList())
                .build();
    }
}
