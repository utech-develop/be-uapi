package com.unou.presentation.rest.controller;

import com.unou.application.dto.result.SampleResult;
import com.unou.application.port.in.CreateSampleUseCase;
import com.unou.application.port.in.GetSampleUseCase;
import com.unou.application.port.in.ListSamplesUseCase;
import com.unou.application.port.in.UpdateSampleUseCase;
import com.unou.application.port.in.DeleteSampleUseCase;
import com.unou.presentation.rest.mapper.SampleRestMapper;
import com.unou.presentation.rest.request.CreateSampleRequest;
import com.unou.presentation.rest.response.SampleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Only talks to inbound ports (use case interfaces), never to repositories.
 */
@RestController
@RequestMapping("/api/v1/samples")
@RequiredArgsConstructor
public class SampleController {

    private final CreateSampleUseCase createSampleUseCase;
    private final SampleRestMapper sampleRestMapper;
    private final GetSampleUseCase getSampleUseCase;
    private final ListSamplesUseCase listSamplesUseCase;
    private final UpdateSampleUseCase updateSampleUseCase;
    private final DeleteSampleUseCase deleteSampleUseCase;

    @GetMapping
    public List<SampleResponse> list() {
        return listSamplesUseCase.execute().stream().map(sampleRestMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public SampleResponse get(@PathVariable UUID id) {
        return sampleRestMapper.toResponse(getSampleUseCase.execute(id));
    }

    @PutMapping("/{id}")
    public SampleResponse update(@PathVariable UUID id, @Valid @RequestBody CreateSampleRequest request) {
        return sampleRestMapper.toResponse(updateSampleUseCase.execute(sampleRestMapper.toCommand(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteSampleUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<SampleResponse> create(@Valid @RequestBody CreateSampleRequest request) {
        SampleResult result = createSampleUseCase.execute(sampleRestMapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(result.id())
                .toUri();
        return ResponseEntity.created(location).body(sampleRestMapper.toResponse(result));
    }
}
