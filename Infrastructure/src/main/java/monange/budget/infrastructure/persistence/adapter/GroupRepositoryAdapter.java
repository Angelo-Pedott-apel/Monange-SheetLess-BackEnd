package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.Group;
import monange.budget.domain.repository.GroupRepository;
import monange.budget.infrastructure.persistence.jpa.JpaGroupRepository;
import monange.budget.infrastructure.persistence.mapper.GroupMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Component
public class GroupRepositoryAdapter implements GroupRepository {

    private final JpaGroupRepository jpaRepository;
    private final GroupMapper mapper;

    public GroupRepositoryAdapter(JpaGroupRepository jpaRepository, GroupMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Group save(Group group) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(group)));
    }

    @Override
    public Optional<Group> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Group> findByOwnerUserId(UUID ownerId) {
        return jpaRepository.findByOwnerUserId(ownerId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

}

