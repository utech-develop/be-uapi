package com.unou.application.usecase;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.DeleteSampleUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.domain.valueobject.SampleId;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@RequiredArgsConstructor
public class DeleteSampleService implements DeleteSampleUseCase {
    private final SampleRepositoryPort repository;
    @Override @Transactional
    public void execute(UUID id) {
        SampleId sampleId = new SampleId(id);
        if (repository.findById(sampleId).isEmpty()) throw new ResourceNotFoundException("Sample not found: " + id);
        repository.deleteById(sampleId);
    }
}
