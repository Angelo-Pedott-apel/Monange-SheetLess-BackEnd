package monange.budget.api.rest;

import jakarta.validation.Valid;
import monange.budget.api.dto.group.*;
import monange.budget.application.usecase.group.*;
import monange.budget.domain.model.Group;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupController {

    private final CreateGroupUseCase createGroupUseCase;
    private final GetGroupByIdUseCase getGroupByIdUseCase;
    private final ListUserGroupsUseCase listUserGroupsUseCase;
    private final UpdateGroupUseCase updateGroupUseCase;
    private final DeleteGroupUseCase deleteGroupUseCase;

    public GroupController(CreateGroupUseCase createGroupUseCase,
                           GetGroupByIdUseCase getGroupByIdUseCase,
                           ListUserGroupsUseCase listUserGroupsUseCase,
                           UpdateGroupUseCase updateGroupUseCase,
                           DeleteGroupUseCase deleteGroupUseCase) {
        this.createGroupUseCase = createGroupUseCase;
        this.getGroupByIdUseCase = getGroupByIdUseCase;
        this.listUserGroupsUseCase = listUserGroupsUseCase;
        this.updateGroupUseCase = updateGroupUseCase;
        this.deleteGroupUseCase = deleteGroupUseCase;
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(
            @Valid @RequestBody CreateGroupRequest request,
            Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getUserId();

        Group group = createGroupUseCase.execute(request.getName(), userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GroupResponse.fromDomain(group));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupResponse> getGroupById(
            @PathVariable UUID id,
            Authentication authentication) {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getUserId();
        Group group = getGroupByIdUseCase.execute(id, userId);

        return ResponseEntity.ok(GroupResponse.fromDomain(group));
    }

    @GetMapping
    public ResponseEntity<GroupListResponse> listUserGroups(Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getUserId();
        List<Group> groups = listUserGroupsUseCase.execute(userId);

        return ResponseEntity.ok(GroupListResponse.fromDomain(groups));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GroupResponse> updateGroup(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateGroupRequest request,
            Authentication authentication) {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getUserId();
        Group group = updateGroupUseCase.execute(id, request.getName(), userId);

        return ResponseEntity.ok(GroupResponse.fromDomain(group));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(
            @PathVariable UUID id,
            Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getUserId();
        deleteGroupUseCase.execute(id, userId);

        return ResponseEntity.noContent().build();
    }
}