package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.GroupMember;
import monange.budget.domain.repository.GroupMemberRepository;
import monange.budget.infrastructure.persistence.jpa.JpaGroupMemberRepository;
import monange.budget.infrastructure.persistence.mapper.GroupMemberMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GroupMemberRepositoryAdapter implements GroupMemberRepository {

    private final JpaGroupMemberRepository jpaRepository;
    private final GroupMemberMapper mapper;

    public GroupMemberRepositoryAdapter(JpaGroupMemberRepository jpaRepository,
                                        GroupMemberMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public GroupMember save(GroupMember member) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(member)));
    }

    @Override
    public Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId) {
        return jpaRepository.findByGroupIdAndUserId(groupId, userId)
                .map(mapper::toDomain);
    }

    @Override
    public List<GroupMember> findByGroupId(UUID groupId) {
        return jpaRepository.findByGroupId(groupId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<GroupMember> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void delete(GroupMember member) {
        jpaRepository.deleteById(member.getId());
    }

    @Override
    public boolean existsByGroupIdAndUserId(UUID groupId, UUID userId) {
        return jpaRepository.existsByGroupIdAndUserId(groupId, userId);
    }
}