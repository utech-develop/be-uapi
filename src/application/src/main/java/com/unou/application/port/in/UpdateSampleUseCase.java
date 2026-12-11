package com.unou.application.port.in;

import com.unou.application.dto.command.UpdateSampleCommand;
import com.unou.application.dto.result.SampleResult;

public interface UpdateSampleUseCase {
    SampleResult execute(UpdateSampleCommand command);
}
