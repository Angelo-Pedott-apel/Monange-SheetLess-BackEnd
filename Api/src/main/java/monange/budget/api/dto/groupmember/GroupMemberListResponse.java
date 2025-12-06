package monange.budget.api.dto.groupmember;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GroupMemberListResponse {

    private List<GroupMemberResponse> members;

    public static GroupMemberListResponse fromDomain(List<monange.budget.domain.model.GroupMember> members) {
        return new GroupMemberListResponse(
                members.stream()
                        .map(GroupMemberResponse::fromDomain)
                        .toList()
        );
    }
}
