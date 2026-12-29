package com.unou.bootstrap.config;

import com.unou.application.port.in.*;
import com.unou.application.port.out.*;
import com.unou.application.usecase.*;
import java.math.BigDecimal;
import org.springframework.core.env.Environment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrganizationUseCaseConfig {
    @Bean AuthUseCase authUseCase(AuthPort port, AccessTokenPort tokens, OtpDispatcher otp, SocialTokenVerifierPort socialTokens) {
        return new AuthService(port, tokens, otp, socialTokens);
    }
    @Bean SystemAdminUseCase systemAdminUseCase(SystemAdminPort port) { return new SystemAdminService(port); }

    @Bean
    OrganizationCompanyUseCase organizationCompany(OrganizationCompanyPort port) {
        return new OrganizationCompanyService(port);
    }

    @Bean
    OrganizationStaffUseCase organizationStaff(OrganizationStaffPort port) {
        return new OrganizationStaffService(port);
    }

    @Bean
    OrganizationAttendanceUseCase organizationAttendance(OrganizationAttendancePort port) {
        return new OrganizationAttendanceService(port);
    }

    @Bean
    OrganizationBillingUseCase organizationBilling(OrganizationBillingPort port, Environment env) {
        var settings = new OrganizationBillingService.Settings(env.getProperty("org.vietqr-url", ""),
                env.getProperty("org.card-url", ""), env.getProperty("org.sms-price", Long.class, 0L),
                env.getProperty("org.vat-rate", BigDecimal.class, BigDecimal.TEN));
        return new OrganizationBillingService(port, settings);
    }

    @Bean
    OrganizationEventUseCase organizationEvent(OrganizationEventPort port) {
        return new OrganizationEventService(port);
    }
}
