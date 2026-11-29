package io.github.julianachavespalm.cardgateway.domain;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

@AnalyzeClasses(
    packages = "io.github.julianachavespalm.cardgateway",
    importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureTest {

    @ArchTest
    public static final ArchRule dominioDeveSerIsoladoDeFrameworks =
        classes()
            .that().resideInAPackage("..cardgateway.domain..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..cardgateway.domain..", "java..")
            .because("O domínio deve permanecer isolado de frameworks web, bibliotecas de terceiros ou tecnologias de persistência.");
}
