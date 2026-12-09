package org.ikigaidigital;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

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
}
