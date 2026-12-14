package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.DestinationResult;

public interface GetDestinationBySlugUseCase {
    DestinationResult execute(String slug);
}
