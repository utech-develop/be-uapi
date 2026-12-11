package com.unou.application.port.in;

import com.unou.application.dto.result.SampleResult;
import java.util.List;

public interface ListSamplesUseCase {
    List<SampleResult> execute();
}
