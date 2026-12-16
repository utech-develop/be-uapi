package com.unou.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "com.unou", importOptions = ImportOption.DoNotIncludeTests.class)
class OrganizationArchitectureTest {
    @ArchTest
    static final ArchRule adapters_delegate_queries_to_repositories = noClasses()
            .that().resideInAPackage("..persistence.adapter.organization..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework.jdbc..", "java.sql..", "jakarta.persistence..", "org.hibernate..");

    @ArchTest
    static final ArchRule repositories_do_not_invoke_business_services = noClasses()
            .that().resideInAPackage("..persistence.repository.organization..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application.usecase..", "..application.port.in..", "..application.exception..");
}
