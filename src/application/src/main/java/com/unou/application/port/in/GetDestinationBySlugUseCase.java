package com.unou.application.port.in;

import com.unou.domain.model.travel.Destination;

public interface GetDestinationBySlugUseCase {
    Destination execute(String slug);
}
