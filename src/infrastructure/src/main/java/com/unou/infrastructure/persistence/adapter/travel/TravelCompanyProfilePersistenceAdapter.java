package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.port.out.TravelCompanyProfilePort;
import com.unou.domain.model.travel.TourSummary;
import com.unou.domain.model.travel.TravelCompanyProfile;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TravelCompanyProfilePersistenceAdapter implements TravelCompanyProfilePort {
    private final CompanyJpaRepository companies;
    private final TourJpaRepository tours;
    @Override @Transactional(readOnly = true)
    public Optional<TravelCompanyProfile> findVerifiedBySlug(String slug) {
        return companies.findBySlugAndStatusAndVerificationStatus(slug, CompanyStatus.ACTIVE, VerificationStatus.VERIFIED)
                .map(c -> new TravelCompanyProfile(c.getId(), c.getSlug(), c.getName(), c.getHotline(), c.getEmail(),
                        c.getAddress(), c.getLogoUrl(), c.getDescription(),
                        tours.findByCompanyIdAndStatusOrderByNextDepartureAsc(c.getId(), TourStatus.PUBLISHED).stream().map(this::toSummary).toList()));
    }
    private TourSummary toSummary(TourJpaEntity t) {
        return new TourSummary(t.getId(), t.getSlug(), t.getTitle(), t.getDurationDays(), t.getDurationNights(), t.getDepartFrom(),
                t.getPriceFrom(), t.getNextDeparture(), t.getCategory() == null ? null : t.getCategory().getName(), t.getCompanyId(), t.getStatus().name());
    }
}
