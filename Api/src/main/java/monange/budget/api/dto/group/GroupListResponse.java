package monange.budget.api.dto.group;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GroupListResponse {

    private List<GroupResponse> groups;

    public static GroupListResponse fromDomain(List<monange.budget.domain.model.Group> groups) {
        return new GroupListResponse(
                groups.stream()
                        .map(GroupResponse::fromDomain)
                        .toList()
        );
    }
}
