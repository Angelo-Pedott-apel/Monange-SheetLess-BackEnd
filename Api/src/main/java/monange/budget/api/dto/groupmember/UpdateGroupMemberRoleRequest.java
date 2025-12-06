package monange.budget.api.dto.groupmember;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import monange.budget.domain.model.GroupRole;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGroupMemberRoleRequest {

    @NotNull(message = "Role is required")
    private GroupRole role;
}
