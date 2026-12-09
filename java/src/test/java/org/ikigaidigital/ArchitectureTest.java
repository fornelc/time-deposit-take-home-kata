package org.ikigaidigital;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import java.time.LocalDate;
import java.time.ZoneId;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "org.ikigaidigital", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    /** Hexagonal architecture: the adapters depend on the business code, never the reverse. */
    @ArchTest
    static final ArchRule businessCodeDoesNotDependOnAdapters =
            noClasses().that().resideOutsideOfPackage("..adapter..")
                    .should().dependOnClassesThat().resideInAPackage("..adapter..");

    /** The domain is plain Java: no application, adapter or framework classes. */
    @ArchTest
    static final ArchRule domainDependsOnNothingButJava =
            classes().that().resideInAPackage("org.ikigaidigital.domain..")
                    .should().onlyDependOnClassesThat()
                    .resideInAnyPackage("org.ikigaidigital.domain..", "java..");

    /** The two adapters only talk through the application ports, never to each other. */
    @ArchTest
    static final ArchRule webAdapterDoesNotUsePersistenceAdapter =
            noClasses().that().resideInAPackage("..adapter.web..")
                    .should().dependOnClassesThat().resideInAPackage("..adapter.persistence..");

    @ArchTest
    static final ArchRule persistenceAdapterDoesNotUseWebAdapter =
            noClasses().that().resideInAPackage("..adapter.persistence..")
                    .should().dependOnClassesThat().resideInAPackage("..adapter.web..");

    /** Today comes from the injected Clock, so tests can fix it. */
    @ArchTest
    static final ArchRule todayIsNeverReadFromTheSystemClock =
            noClasses().should().callMethod(LocalDate.class, "now")
                    .orShould().callMethod(LocalDate.class, "now", ZoneId.class);
}
