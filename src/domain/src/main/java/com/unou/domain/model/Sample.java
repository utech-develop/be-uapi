package com.unou.domain.model;

import com.unou.domain.valueobject.SampleId;

import java.util.Objects;

/**
 * Sample aggregate root. Pure Java: no Spring / JPA annotations.
 * The JPA representation lives in infrastructure (SampleJpaEntity).
 */
public class Sample {

    private final SampleId id;
    private String name;

    /** Rehydration constructor (used by mappers when loading from storage). */
    public Sample(SampleId id, String name) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = name;
    }

    /**
     * Factory method creating a brand-new Sample.
     */
    public static Sample create(String name) {
        validateName(name);
        return new Sample(SampleId.newId(), name.trim());
    }

    public void rename(String name) {
        validateName(name);
        this.name = name.trim();
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new com.unou.domain.exception.DomainException("Sample name must not be blank");
        }
        if (name.trim().length() > 255) {
            throw new com.unou.domain.exception.DomainException("Sample name must be at most 255 characters");
        }
    }

    public SampleId getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
