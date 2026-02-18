package info.adamdziedzic.pillstack;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * Architecture tests for PillStack module enforcing Hexagonal Architecture rules.
 */
class PillStackArchitectureTest {

    private final JavaClasses appClasses = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("info.adamdziedzic.pillstack");

    @Test
    void domainLayerShouldNotDependOnApplicationOrInfrastructure() {
        ArchRule rule = layeredArchitecture()
                .consideringOnlyDependenciesInLayers()  // Changed from consideringAllDependencies() to ignore external deps
                .optionalLayer("Domain").definedBy("info.adamdziedzic.pillstack.domain..")
                .optionalLayer("Application").definedBy("info.adamdziedzic.pillstack.application..")
                .optionalLayer("Infrastructure").definedBy("info.adamdziedzic.pillstack.infrastructure..")
                
                .whereLayer("Domain").mayNotAccessAnyLayer()
                .whereLayer("Application").mayOnlyAccessLayers("Domain")
                .whereLayer("Infrastructure").mayOnlyAccessLayers("Domain", "Application");

        rule.check(appClasses);
    }

    @Test
    void domainModelShouldNotDependOnSpring() {
        ArchRule rule = classes()
                .that().resideInAPackage("info.adamdziedzic.pillstack.domain.model..")
                .should().onlyDependOnClassesThat()
                .resideOutsideOfPackages("org.springframework..", "jakarta.persistence..");

        rule.allowEmptyShould(true).check(appClasses);
    }

    @Test
    void portsShouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("info.adamdziedzic.pillstack.domain.port..")
                .and().haveSimpleNameNotEndingWith("Command")
                .and().haveSimpleNameNotEndingWith("Query")
                .and().haveSimpleNameNotEndingWith("Result")
                .should().beInterfaces();

        rule.allowEmptyShould(true).check(appClasses);
    }

    @Test
    void controllersShouldResideInWebPackage() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("Controller")
                .should().resideInAPackage("info.adamdziedzic.pillstack.infrastructure.adapter.web..");

        rule.allowEmptyShould(true).check(appClasses);
    }

    @Test
    void applicationServicesShouldImplementInputPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("info.adamdziedzic.pillstack.application..")
                .and().haveSimpleNameEndingWith("Service")
                .should().implement(
                    new DescribedPredicate<JavaClass>("an input port from domain.port.in") {
                        @Override
                        public boolean test(JavaClass javaClass) {
                            return javaClass.getPackageName().contains("domain.port.in");
                        }
                    }
                );

        rule.allowEmptyShould(true).check(appClasses);
    }
}
