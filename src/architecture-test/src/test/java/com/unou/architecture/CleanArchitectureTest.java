package com.unou.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

@AnalyzeClasses(packages = "com.unou", importOptions = ImportOption.DoNotIncludeTests.class)
class CleanArchitectureTest {

    private static final String DOMAIN = "com.unou.domain..";
    private static final String APPLICATION = "com.unou.application..";
    private static final String INFRASTRUCTURE = "com.unou.infrastructure..";
    private static final String PRESENTATION = "com.unou.presentation..";
    private static final String BOOTSTRAP = "com.unou.bootstrap..";

    /** Dependencies only point inwards. */
    @ArchTest
    static final ArchRule layer_dependencies_point_inwards = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Domain").definedBy(DOMAIN)
            .layer("Application").definedBy(APPLICATION)
            .layer("Infrastructure").definedBy(INFRASTRUCTURE)
            .layer("Presentation").definedBy(PRESENTATION)
            .layer("Bootstrap").definedBy(BOOTSTRAP)
            .whereLayer("Bootstrap").mayNotBeAccessedByAnyLayer()
            .whereLayer("Presentation").mayOnlyBeAccessedByLayers("Bootstrap")
            .whereLayer("Infrastructure").mayOnlyBeAccessedByLayers("Bootstrap")
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Presentation", "Infrastructure", "Bootstrap")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Bootstrap");

    /** Domain is plain Java: only the JDK and itself (Lombok is compile-time only). */
    @ArchTest
    static final ArchRule domain_is_framework_free = classes()
            .that().resideInAPackage(DOMAIN)
            .should().onlyDependOnClassesThat().resideInAnyPackage(DOMAIN, "java..", "lombok..");

    /** Application: domain + JDK + spring-tx + MapStruct (+ Lombok, compile-time) only. */
    @ArchTest
    static final ArchRule application_only_depends_on_domain = classes()
            .that().resideInAPackage(APPLICATION)
            .should().onlyDependOnClassesThat().resideInAnyPackage(
                    APPLICATION, DOMAIN, "java..",
                    "org.springframework.transaction..",
                    "org.mapstruct..", "javax.annotation.processing..", "lombok..");

    /** Presentation talks to application only, never to domain or infrastructure. */
    @ArchTest
    static final ArchRule presentation_does_not_depend_on_domain_or_infrastructure = noClasses()
            .that().resideInAPackage(PRESENTATION)
            .should().dependOnClassesThat().resideInAnyPackage(DOMAIN, INFRASTRUCTURE);

    /** Controllers only call inbound ports (use case interfaces). */
    @ArchTest
    static final ArchRule controllers_only_use_inbound_ports = noClasses()
            .that().resideInAPackage("com.unou.presentation.rest.controller..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.unou.application.port.out..",
                    "com.unou.application.usecase..",
                    "..persistence..",
                    "org.springframework.data..");

    /** Use cases are wired in bootstrap, not via Spring stereotypes. */
    @ArchTest
    static final ArchRule use_cases_have_no_spring_stereotype = noClasses()
            .that().resideInAPackage("com.unou.application.usecase..")
            .should().beAnnotatedWith("org.springframework.stereotype.Service")
            .orShould().beAnnotatedWith("org.springframework.stereotype.Component");

    /** Domain models are not JPA entities; JPA entities stay in infrastructure. */
    @ArchTest
    static final ArchRule jpa_entities_live_in_infrastructure = classes()
            .that().areAnnotatedWith("jakarta.persistence.Entity")
            .should().resideInAPackage("com.unou.infrastructure.persistence.entity..");

    /** Spring Data repositories stay in infrastructure. */
    @ArchTest
    static final ArchRule spring_data_repositories_live_in_infrastructure = classes()
            .that().areAssignableTo("org.springframework.data.repository.Repository")
            .should().resideInAPackage("com.unou.infrastructure.persistence.repository..");

    /** Constructor injection only. */
    @ArchTest
    static final ArchRule no_field_injection = NO_CLASSES_SHOULD_USE_FIELD_INJECTION;
}
