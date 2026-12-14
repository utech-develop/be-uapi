package com.unou.application.port.in;

import com.unou.domain.model.travel.TravelCompanyProfile;

public interface GetTravelCompanyProfileUseCase { TravelCompanyProfile execute(String slug); }
