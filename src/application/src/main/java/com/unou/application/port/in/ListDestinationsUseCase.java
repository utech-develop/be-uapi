package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.DestinationResult;
import java.util.List;

public interface ListDestinationsUseCase {
    List<DestinationResult> execute();
}
