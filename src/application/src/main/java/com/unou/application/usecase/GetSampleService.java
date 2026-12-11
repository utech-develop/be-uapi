package com.unou.application.usecase;

import com.unou.application.dto.result.SampleResult;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.mapper.SampleResultMapper;
import com.unou.application.port.in.GetSampleUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.domain.valueobject.SampleId;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@RequiredArgsConstructor
public class GetSampleService implements GetSampleUseCase {
    private final SampleRepositoryPort repository;
    private final SampleResultMapper mapper;
    @Override @Transactional(readOnly = true)
    public SampleResult execute(UUID id) {
        return repository.findById(new SampleId(id)).map(mapper::toResult)
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + id));
    }
}
