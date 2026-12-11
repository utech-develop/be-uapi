package com.unou.application.usecase;

import com.unou.application.dto.command.CreateSampleCommand;
import com.unou.application.dto.result.SampleResult;
import com.unou.application.mapper.SampleResultMapper;
import com.unou.application.port.in.CreateSampleUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.domain.model.Sample;
import com.unou.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link CreateSampleUseCase}.
 * No Spring stereotype annotation: the bean is declared in bootstrap (UseCaseConfig).
 */
@RequiredArgsConstructor
public class CreateSampleService implements CreateSampleUseCase {

    private final SampleRepositoryPort sampleRepositoryPort;
    private final SampleResultMapper sampleResultMapper;

    @Override
    @Transactional
    public SampleResult execute(CreateSampleCommand command) {
        try {
            Sample saved = sampleRepositoryPort.save(Sample.create(command.name()));
            return sampleResultMapper.toResult(saved);
        } catch (DomainException ex) {
            throw new com.unou.application.exception.ApplicationException(ex.getMessage(), ex);
        }
    }
}
