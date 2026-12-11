package com.unou.application.port.in;

import com.unou.application.dto.command.CreateSampleCommand;
import com.unou.application.dto.result.SampleResult;

/**
 * Inbound port: create a new Sample.
 */
public interface CreateSampleUseCase {

    SampleResult execute(CreateSampleCommand command);
}
