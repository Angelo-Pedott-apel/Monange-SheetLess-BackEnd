package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.Category;
import monange.budget.domain.repository.CategoryRepository;
import monange.budget.infrastructure.persistence.jpa.JpaCategoryRepository;
import monange.budget.infrastructure.persistence.mapper.CategoryMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Component
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaRepository;
    private final CategoryMapper mapper;

    public CategoryRepositoryAdapter(JpaCategoryRepository jpaRepository,
                                     CategoryMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Category save(Category category) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(category)));
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Category> findByGroupId(UUID groupId) {
        return jpaRepository.findByGroupId(groupId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByGroupIdAndName(UUID groupId, String name) {
        return jpaRepository.existsByGroupIdAndName(groupId, name);
    }
    @Override
    public boolean hasTransactions(UUID categoryId) {
        // TODO: Implement
        return false;
    }

    @Override
    public Optional<Category> findByNameIgnoreCaseAndGroupId(String name, UUID groupId) {
        return jpaRepository.findByNameIgnoreCaseAndGroupId(name, groupId).map(mapper::toDomain);
    }
}

