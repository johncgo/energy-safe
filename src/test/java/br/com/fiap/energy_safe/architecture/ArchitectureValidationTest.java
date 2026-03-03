package br.com.fiap.energy_safe.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.properties.CanBeAnnotated;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.Architectures;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Set;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Suite de validacao arquitetural com ArchUnit.
 * Garante o cumprimento das restricoes de camadas, dependencias e convencoes estruturais.
 */
class ArchitectureValidationTest {
    private static final Set<String> PUBLIC_CONTROLLER_CLASSES = Set.of("AuthController", "WhoiamController");


    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule controllers_must_be_rest_controllers =
            classes()
                    .that().resideInAPackage("..controller")
                    .and().haveSimpleNameEndingWith("Controller")
                    .should().beAnnotatedWith(org.springframework.web.bind.annotation.RestController.class);

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule services_must_be_annotated =
            classes()
                    .that().resideInAPackage("..service")
                    .and().haveSimpleNameEndingWith("Service")
                    .should().beAnnotatedWith(org.springframework.stereotype.Service.class);

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule repositories_must_be_interfaces =
            classes()
                    .that().haveSimpleNameEndingWith("Repository")
                    .should().beInterfaces();

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule repositories_must_stay_in_repository_packages =
            classes()
                    .that().haveSimpleNameEndingWith("Repository")
                    .should().resideInAnyPackage("..repository..", "..security.user..");

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule controller_must_not_access_repository_or_entity =
            noClasses()
                    .that().resideInAPackage("..controller..")
                    .should().dependOnClassesThat().resideInAnyPackage("..repository..", "..entity..");

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule services_must_not_depend_on_controller =
            noClasses()
                    .that().resideInAPackage("..service..")
                    .should().dependOnClassesThat().resideInAPackage("..controller");

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule repositories_only_accessed_by_service_or_security =
            classes()
                    .that().haveSimpleNameEndingWith("Repository")
                    .should().onlyHaveDependentClassesThat()
                    .resideInAnyPackage(
                            "..service..",
                            "..security..",
                            "..repository..",
                            "..security.user..",
                            "org.springframework..",
                            "java..",
                            "jdk..",
                            "javax..",
                            "jakarta.."
                    );

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule endpoints_must_define_authorization_or_be_public_controller =
            methods()
                    .that(areEndpointMethodsInControllers())
                    .should(haveAuthorizationOrBePublicEndpointController());

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule no_field_injection_with_autowired =
            fields()
                    .that().areDeclaredInClassesThat().resideInAPackage("br.com.fiap.energy_safe..")
                    .should().notBeAnnotatedWith(Autowired.class);

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule services_must_not_depend_on_web_layer_types =
            noClasses()
                    .that().resideInAPackage("..service..")
                    .should().dependOnClassesThat().resideInAnyPackage("org.springframework.web..", "jakarta.servlet..");

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule global_exception_handler_must_be_controller_advice =
            classes()
                    .that().haveSimpleName("GlobalExceptionHandler")
                    .should().beAnnotatedWith(ControllerAdvice.class)
                    .andShould().resideInAPackage("..exception..");

    @ArchTest
    static final com.tngtech.archunit.lang.ArchRule layered_architecture_must_be_respected =
            Architectures.layeredArchitecture()
                    .consideringOnlyDependenciesInLayers()
                    .layer("Controller").definedBy("..controller")
                    .layer("ApiContract").definedBy("..controller.payload..", "..dto..")
                    .layer("Service").definedBy("..service..")
                    .layer("Repository").definedBy("..repository..")
                    .layer("Security").definedBy("..security..")
                    .layer("Entity").definedBy("..entity..")
                    .whereLayer("Controller").mayOnlyAccessLayers("Service", "Security", "ApiContract")
                    .whereLayer("ApiContract").mayOnlyAccessLayers("Security")
                    .whereLayer("Service").mayOnlyAccessLayers("Repository", "Security", "Entity", "ApiContract")
                    .whereLayer("Repository").mayOnlyAccessLayers("Entity", "Security")
                    .whereLayer("Entity").mayNotAccessAnyLayer()
                    .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service", "Security")
                    .whereLayer("Entity").mayOnlyBeAccessedByLayers("Repository", "Service", "Security");

    private static boolean isEndpointMethod(JavaMethod method) {
        return isAnnotatedWithAny(
                method,
                GetMapping.class,
                PostMapping.class,
                PutMapping.class,
                DeleteMapping.class,
                PatchMapping.class,
                RequestMapping.class
        );
    }

    private static DescribedPredicate<JavaMethod> areEndpointMethodsInControllers() {
        return new DescribedPredicate<>("be an endpoint method declared in controller package") {
            @Override
            public boolean test(JavaMethod method) {
                return method.getOwner().getPackageName().contains(".controller")
                        && isEndpointMethod(method);
            }
        };
    }

    @SafeVarargs
    private static boolean isAnnotatedWithAny(CanBeAnnotated element, Class<? extends java.lang.annotation.Annotation>... annotations) {
        for (Class<? extends java.lang.annotation.Annotation> annotation : annotations) {
            if (element.isAnnotatedWith(annotation)) {
                return true;
            }
        }
        return false;
    }

    private static ArchCondition<JavaMethod> haveAuthorizationOrBePublicEndpointController() {
        return new ArchCondition<>("declare @PreAuthorize or belong to an explicitly public controller") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                String ownerSimpleName = method.getOwner().getSimpleName();
                boolean isPublicController = PUBLIC_CONTROLLER_CLASSES.contains(ownerSimpleName);
                boolean hasMethodSecurity = method.isAnnotatedWith(PreAuthorize.class);
                boolean hasClassSecurity = method.getOwner().isAnnotatedWith(PreAuthorize.class);
                boolean satisfied = isPublicController || hasMethodSecurity || hasClassSecurity;
                String message = method.getFullName() + " must be secured with @PreAuthorize or be in a public controller";
                events.add(new SimpleConditionEvent(method, satisfied, message));
            }
        };
    }
}
