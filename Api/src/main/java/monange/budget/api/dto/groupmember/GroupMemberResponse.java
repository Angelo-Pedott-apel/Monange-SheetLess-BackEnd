package monange.budget.api.dto.groupmember;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import monange.budget.domain.model.GroupRole;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberResponse {

    private Long id;
    private UUID groupId;
    private UUID userId;
    private GroupRole role;
    private Instant joinedAt;

    public static GroupMemberResponse fromDomain(monange.budget.domain.model.GroupMember member) {
        return GroupMemberResponse.builder()
                .id(member.getId())
                .groupId(member.getGroupId())
                .userId(member.getUserId())
                .role(member.getRole())
                .joinedAt(member.getJoinedAt())
                .build();
    }
}
