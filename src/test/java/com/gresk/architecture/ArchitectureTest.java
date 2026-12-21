package com.gresk.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import org.springframework.data.repository.Repository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.annotatedWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;
import static com.tngtech.archunit.library.freeze.FreezingArchRule.freeze;

/**
 * Reglas de dependencia de {@code docs/engineering/conventions.md} para todo el backend.
 *
 * <p>Las violaciones que ya existían están congeladas en {@code src/test/resources/archunit_store}:
 * una nueva rompe el build y, al corregir una antigua, el test la borra del almacén (hay que
 * comitear ese cambio; en CI el almacén es de solo lectura).
 */
@AnalyzeClasses(packages = "com.gresk", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final Pattern MODULE = Pattern.compile("com\\.gresk\\.modules\\.(\\w+)(?:\\.(.+))?");

    @ArchTest
    static final ArchRule el_dominio_no_depende_de_spring_jpa_ni_infraestructura = freeze(
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..", "jakarta.persistence..", "org.hibernate..", "..infrastructure.."));

    @ArchTest
    static final ArchRule el_dominio_no_depende_de_la_aplicacion = freeze(
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAPackage("com.gresk..application.."));

    @ArchTest
    static final ArchRule la_aplicacion_no_depende_de_infraestructura = freeze(
            noClasses().that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..infrastructure.."));

    @ArchTest
    static final ArchRule un_modulo_solo_usa_la_api_de_otro = freeze(
            classes().that().resideInAPackage("com.gresk.modules..")
                    .should(usarSoloLaApiDeOtrosModulos()));

    @ArchTest
    static final ArchRule shared_no_depende_de_modulos =
            noClasses().that().resideInAPackage("com.gresk.shared..")
                    .should().dependOnClassesThat().resideInAPackage("com.gresk.modules..");

    /** Lo transversal vive en {@code shared.infrastructure} y lo demás, en su módulo. */
    @ArchTest
    static final ArchRule no_vuelve_el_paquete_infrastructure_raiz =
            noClasses().should().resideInAPackage("com.gresk.infrastructure..");

    @ArchTest
    static final ArchRule las_entidades_jpa_viven_en_persistencia = freeze(
            classes().that().areAnnotatedWith(Entity.class)
                    .should().resideInAPackage("..infrastructure.persistence.."));

    @ArchTest
    static final ArchRule los_controllers_viven_en_web = freeze(
            classes().that().areAnnotatedWith(RestController.class)
                    .should().resideInAPackage("..infrastructure.web.."));

    @ArchTest
    static final ArchRule los_controllers_no_usan_repositorios_ni_entidades = freeze(
            noClasses().that().areAnnotatedWith(RestController.class)
                    .should().dependOnClassesThat(sonRepositoriosOEntidades()));

    @ArchTest
    static final ArchRule solo_shared_tiene_controller_advice =
            noClasses().that().resideOutsideOfPackage("com.gresk.shared.infrastructure.web..")
                    .should().beMetaAnnotatedWith(ControllerAdvice.class);

    @ArchTest
    static final ArchRule sin_system_out_ni_print_stack_trace = NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;

    @ArchTest
    static final ArchRule sin_java_util_logging = NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;

    private static DescribedPredicate<JavaClass> sonRepositoriosOEntidades() {
        return assignableTo(Repository.class)
                .or(simpleNameEndingWith("Repository"))
                .or(simpleNameEndingWith("RepositoryPort"))
                .or(annotatedWith(Entity.class))
                .as("son repositorios o entidades JPA");
    }

    private static ArchCondition<JavaClass> usarSoloLaApiDeOtrosModulos() {
        return new ArchCondition<>("usar solo el paquete api de otros módulos") {
            @Override
            public void check(JavaClass origin, ConditionEvents events) {
                String module = moduleOf(origin).orElseThrow();
                for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                    JavaClass target = dependency.getTargetClass().getBaseComponentType();
                    boolean foreign = moduleOf(target).filter(other -> !other.equals(module)).isPresent();
                    if (foreign && !isApi(target)) {
                        events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                    }
                }
            }
        };
    }

    private static Optional<String> moduleOf(JavaClass javaClass) {
        Matcher matcher = MODULE.matcher(javaClass.getPackageName());
        return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    private static boolean isApi(JavaClass javaClass) {
        Matcher matcher = MODULE.matcher(javaClass.getPackageName());
        return matcher.matches() && matcher.group(2) != null
                && (matcher.group(2).equals("api") || matcher.group(2).startsWith("api."));
    }
}
