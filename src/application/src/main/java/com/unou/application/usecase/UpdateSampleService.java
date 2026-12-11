package com.unou.application.usecase;

import com.unou.application.dto.command.UpdateSampleCommand;
import com.unou.application.dto.result.SampleResult;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.mapper.SampleResultMapper;
import com.unou.application.port.in.UpdateSampleUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.domain.exception.DomainException;
import com.unou.domain.valueobject.SampleId;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class UpdateSampleService implements UpdateSampleUseCase {
    private final SampleRepositoryPort repository;
    private final SampleResultMapper mapper;
    @Override @Transactional
    public SampleResult execute(UpdateSampleCommand command) {
        var sample = repository.findById(new SampleId(command.id()))
                .orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + command.id()));
        try { sample.rename(command.name()); }
        catch (DomainException ex) { throw new com.unou.application.exception.ApplicationException(ex.getMessage(), ex); }
        return mapper.toResult(repository.save(sample));
    }
}
