package monange.budget.api.rest;

import jakarta.validation.Valid;
import monange.budget.api.dto.groupmember.*;
import monange.budget.application.usecase.groupmember.*;
import monange.budget.domain.model.GroupMember;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/members")
public class GroupMemberController {

    private final AddGroupMemberUseCase addGroupMemberUseCase;
    private final ListGroupMembersUseCase listGroupMembersUseCase;
    private final UpdateGroupMemberRoleUseCase updateGroupMemberRoleUseCase;
    private final RemoveGroupMemberUseCase removeGroupMemberUseCase;

    public GroupMemberController(AddGroupMemberUseCase addGroupMemberUseCase,
                                 ListGroupMembersUseCase listGroupMembersUseCase,
                                 UpdateGroupMemberRoleUseCase updateGroupMemberRoleUseCase,
                                 RemoveGroupMemberUseCase removeGroupMemberUseCase) {
        this.addGroupMemberUseCase = addGroupMemberUseCase;
        this.listGroupMembersUseCase = listGroupMembersUseCase;
        this.updateGroupMemberRoleUseCase = updateGroupMemberRoleUseCase;
        this.removeGroupMemberUseCase = removeGroupMemberUseCase;
    }

    @PostMapping
    public ResponseEntity<GroupMemberResponse> addGroupMember(
            @PathVariable UUID groupId,
            @Valid @RequestBody AddGroupMemberRequest request,
            Authentication authentication) {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID requestingUserId = principal.getUserId();
        GroupMember member = addGroupMemberUseCase.execute(
                groupId,
                request.getUserId(),
                request.getRole(),
                requestingUserId
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GroupMemberResponse.fromDomain(member));
    }

    @GetMapping
    public ResponseEntity<GroupMemberListResponse> listGroupMembers(
            @PathVariable UUID groupId,
            Authentication authentication) {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getUserId();

        List<GroupMember> members = listGroupMembersUseCase.execute(groupId, userId);

        return ResponseEntity.ok(GroupMemberListResponse.fromDomain(members));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<GroupMemberResponse> updateGroupMemberRole(
            @PathVariable UUID groupId,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateGroupMemberRoleRequest request,
            Authentication authentication) {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID requestingUserId = principal.getUserId();
        GroupMember member = updateGroupMemberRoleUseCase.execute(
                groupId,
                userId,
                request.getRole(),
                requestingUserId
        );

        return ResponseEntity.ok(GroupMemberResponse.fromDomain(member));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeGroupMember(
            @PathVariable UUID groupId,
            @PathVariable UUID userId,
            Authentication authentication) {

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        UUID requestingUserId = principal.getUserId();

        removeGroupMemberUseCase.execute(groupId, userId, requestingUserId);

        return ResponseEntity.noContent().build();
    }
}