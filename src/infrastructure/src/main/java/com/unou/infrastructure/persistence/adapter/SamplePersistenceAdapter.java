package com.unou.infrastructure.persistence.adapter;

import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.domain.model.Sample;
import com.unou.domain.valueobject.SampleId;
import com.unou.infrastructure.persistence.mapper.SamplePersistenceMapper;
import com.unou.infrastructure.persistence.repository.SampleJpaRepository;
import com.unou.infrastructure.persistence.entity.SampleJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;

/**
 * Implements the outbound persistence port with Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class SamplePersistenceAdapter implements SampleRepositoryPort {

    private final SampleJpaRepository sampleJpaRepository;
    private final SamplePersistenceMapper samplePersistenceMapper;

    @Override
    public Sample save(Sample sample) {
        SampleJpaEntity saved = sampleJpaRepository.save(samplePersistenceMapper.toEntity(sample));
        return samplePersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Sample> findById(SampleId id) {
        return sampleJpaRepository.findById(id.value()).map(samplePersistenceMapper::toDomain);
    }

    @Override
    public List<Sample> findAll() {
        return sampleJpaRepository.findAll().stream().map(samplePersistenceMapper::toDomain).toList();
    }

    @Override
    public void deleteById(SampleId id) {
        sampleJpaRepository.deleteById(id.value());
    }
}
