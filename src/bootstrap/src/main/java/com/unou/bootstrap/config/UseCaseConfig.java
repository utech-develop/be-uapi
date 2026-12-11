package com.unou.bootstrap.config;

import com.unou.application.mapper.SampleResultMapper;
import com.unou.application.port.in.CreateSampleUseCase;
import com.unou.application.port.in.GetSampleUseCase;
import com.unou.application.port.in.ListSamplesUseCase;
import com.unou.application.port.in.UpdateSampleUseCase;
import com.unou.application.port.in.DeleteSampleUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.application.usecase.CreateSampleService;
import com.unou.application.usecase.GetSampleService;
import com.unou.application.usecase.ListSamplesService;
import com.unou.application.usecase.UpdateSampleService;
import com.unou.application.usecase.DeleteSampleService;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers use cases as beans. Use cases carry no Spring stereotype, so the
 * application layer stays framework-free; wiring happens only here.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public SampleResultMapper sampleResultMapper() {
        return Mappers.getMapper(SampleResultMapper.class);
    }

    @Bean
    public CreateSampleUseCase createSampleUseCase(SampleRepositoryPort sampleRepositoryPort,
                                                   SampleResultMapper sampleResultMapper) {
        return new CreateSampleService(sampleRepositoryPort, sampleResultMapper);
    }

    @Bean public GetSampleUseCase getSampleUseCase(SampleRepositoryPort repository, SampleResultMapper mapper) { return new GetSampleService(repository, mapper); }
    @Bean public ListSamplesUseCase listSamplesUseCase(SampleRepositoryPort repository, SampleResultMapper mapper) { return new ListSamplesService(repository, mapper); }
    @Bean public UpdateSampleUseCase updateSampleUseCase(SampleRepositoryPort repository, SampleResultMapper mapper) { return new UpdateSampleService(repository, mapper); }
    @Bean public DeleteSampleUseCase deleteSampleUseCase(SampleRepositoryPort repository) { return new DeleteSampleService(repository); }
}
