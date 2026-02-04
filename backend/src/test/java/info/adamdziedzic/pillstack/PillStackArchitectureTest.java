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
                .consideringAllDependencies()
                .optionalLayer("Domain").definedBy("info.adamdziedzic.pillstack.domain..")
                .optionalLayer("Application").definedBy("info.adamdziedzic.pillstack.application..")
                .optionalLayer("Infrastructure").definedBy("info.adamdziedzic.pillstack.infrastructure..")
                
                .whereLayer("Domain").mayNotAccessAnyLayer()
                .whereLayer("Application").mayOnlyAccessLayers("Domain")
                .whereLayer("Infrastructure").mayOnlyAccessLayers("Domain", "Application")
                
                .ignoreDependency(
                    DescribedPredicate.alwaysTrue(),
                    new DescribedPredicate<JavaClass>("java standard library") {
                        @Override
                        public boolean test(JavaClass javaClass) {
                            return javaClass.getPackageName().startsWith("java.");
                        }
                    }
                );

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
                .should().beInterfaces();

        rule.allowEmptyShould(true).check(appClasses);
    }
}
