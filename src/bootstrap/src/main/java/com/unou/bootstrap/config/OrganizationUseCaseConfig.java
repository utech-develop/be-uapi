package com.unou.bootstrap.config;

import com.unou.application.port.in.*;
import com.unou.application.port.out.*;
import com.unou.application.usecase.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrganizationUseCaseConfig {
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
    OrganizationBillingUseCase organizationBilling(OrganizationBillingPort port) {
        return new OrganizationBillingService(port);
    }
}
