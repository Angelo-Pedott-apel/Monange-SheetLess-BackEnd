package monange.budget.infrastructure.persistence.adapter;

import monange.budget.domain.model.Audit;
import monange.budget.domain.repository.AuditRepository;
import monange.budget.infrastructure.persistence.jpa.JpaAuditRepository;
import monange.budget.infrastructure.persistence.mapper.AuditMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class AuditRepositoryAdapter implements AuditRepository {

    private final JpaAuditRepository jpaRepository;
    private final AuditMapper mapper;

    public AuditRepositoryAdapter(JpaAuditRepository jpaRepository, AuditMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Audit save(Audit audit) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(audit)));
    }

    @Override
    public List<Audit> findByRecordId(UUID recordId) {
        return jpaRepository.findByRecordId(recordId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Audit> findByTableName(String TableName) {
        return jpaRepository.findByTableName(TableName)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Audit> findByChangedBy(UUID userId) {
        return jpaRepository.findByChangedBy(userId)
                .stream().map(mapper::toDomain).toList();
    }
}

