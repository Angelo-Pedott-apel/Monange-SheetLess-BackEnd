package monange.budget.api.dto.group;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupResponse {

    private UUID id;
    private String name;
    private UUID ownerUserId;
    private Instant createdAt;
    private Instant updatedAt;

    public static GroupResponse fromDomain(monange.budget.domain.model.Group group) {
        return GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .ownerUserId(group.getOwnerUserId())
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .build();
    }
}
