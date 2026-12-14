package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.TravelCompanyResult;

public interface GetTravelCompanyProfileUseCase { TravelCompanyResult execute(String slug); }
