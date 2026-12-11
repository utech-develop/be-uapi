package com.unou.application.usecase;

import com.unou.application.dto.result.SampleResult;
import com.unou.application.mapper.SampleResultMapper;
import com.unou.application.port.in.ListSamplesUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RequiredArgsConstructor
public class ListSamplesService implements ListSamplesUseCase {
    private final SampleRepositoryPort repository;
    private final SampleResultMapper mapper;
    @Override @Transactional(readOnly = true)
    public List<SampleResult> execute() {
        return repository.findAll().stream().map(mapper::toResult).toList();
    }
}
