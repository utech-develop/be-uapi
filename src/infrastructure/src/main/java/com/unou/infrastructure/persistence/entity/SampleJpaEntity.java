package com.unou.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "samples")
@Getter
@Setter
@NoArgsConstructor
public class SampleJpaEntity extends BaseJpaEntity {

    @Column(name = "name", nullable = false)
    private String name;
}
