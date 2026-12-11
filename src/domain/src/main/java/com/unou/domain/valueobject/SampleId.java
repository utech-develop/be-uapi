package com.unou.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

/**
 * Identity of the {@link com.unou.domain.model.Sample} aggregate.
 */
public record SampleId(UUID value) {

    public SampleId {
        Objects.requireNonNull(value, "SampleId value must not be null");
    }

    public static SampleId newId() {
        return new SampleId(UUID.randomUUID());
    }
}
