package com.unou.application.port.out;

import com.unou.domain.model.travel.TravelCompanyProfile;
import java.util.Optional;

public interface TravelCompanyProfilePort { Optional<TravelCompanyProfile> findVerifiedBySlug(String slug); }
