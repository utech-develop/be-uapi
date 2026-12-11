package com.unou.application.mapper;

import com.unou.application.dto.result.SampleResult;
import com.unou.domain.model.Sample;
import com.unou.domain.valueobject.SampleId;
import org.mapstruct.Mapper;

import java.util.UUID;

/**
 * Domain -> application DTO mapper. Default component model (no Spring),
 * instantiated in bootstrap via {@code Mappers.getMapper(...)}.
 */
@Mapper
public interface SampleResultMapper {

    SampleResult toResult(Sample sample);

    default UUID map(SampleId id) {
        return id == null ? null : id.value();
    }
}
