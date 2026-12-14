package com.unou.application.port.in;

import com.unou.domain.model.travel.Destination;
import java.util.List;

public interface ListDestinationsUseCase {
    List<Destination> execute();
}
