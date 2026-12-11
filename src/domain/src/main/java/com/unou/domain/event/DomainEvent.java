package com.unou.domain.event;

import java.time.Instant;

/**
 * Marker contract for every domain event.
 */
public interface DomainEvent {

    Instant occurredOn();
}
