package com.unou.application.port.out;

import com.unou.application.dto.result.TourDetailResult;
import java.util.Optional;

public interface TourDetailPort {
    Optional<TourDetailResult> findPublishedBySlug(String slug);
    Optional<TourDetailResult> findByCompanyIdAndSlug(Long companyId, String slug);
}
