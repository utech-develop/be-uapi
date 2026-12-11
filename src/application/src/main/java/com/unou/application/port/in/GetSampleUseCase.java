package com.unou.application.port.in;

import com.unou.application.dto.result.SampleResult;
import java.util.UUID;

public interface GetSampleUseCase {
    SampleResult execute(UUID id);
}
