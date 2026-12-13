package com.unou.application.port.out;

import com.unou.domain.model.Sample;
import com.unou.domain.valueobject.SampleId;

import java.util.Optional;
import java.util.List;

/**
 * Outbound port for Sample persistence. Implemented by infrastructure.persistence.adapter.
 */
public interface SampleRepositoryPort {

    Sample save(Sample sample);

    Optional<Sample> findById(SampleId id);

    List<Sample> findAll();

    void deleteById(SampleId id);
}
