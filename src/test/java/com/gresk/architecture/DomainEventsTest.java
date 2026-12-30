package com.gresk.architecture;

import com.gresk.modules.account.api.event.PromoterRegisteredEvent;
import com.gresk.modules.account.api.event.UserRegisteredEvent;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Todos los eventos de dominio siguen el mismo estilo y están en {@code docs/domain-events.md}. */
class DomainEventsTest {

    /** Crean el perfil en la misma transacción que la cuenta. */
    private static final Set<String> SAME_TRANSACTION = Set.of(UserRegisteredEvent.class.getName(), PromoterRegisteredEvent.class.getName());

    private final JavaClasses classes = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.gresk");
    private final List<JavaClass> events = classes.stream()
            .filter(c -> c.getPackageName().endsWith(".api.event") && !c.getSimpleName().equals("package-info")).toList();

    @Test
    @DisplayName("Son records en pasado, y no hay ninguno fuera de api.event")
    void eventos() {
        assertThat(events).isNotEmpty().allMatch(JavaClass::isRecord).allMatch(c -> c.getSimpleName().endsWith("Event"));
        assertThat(classes.stream().filter(c -> c.getPackageName().contains(".application.event") || c.getPackageName().contains(".domain.event")))
                .isEmpty();
    }

    @Test
    @DisplayName("Se escuchan después del commit y en segundo plano, salvo los del registro")
    void listeners() {
        List<JavaMethod> listeners = classes.stream().flatMap(c -> c.getMethods().stream())
                .filter(m -> m.isAnnotatedWith(TransactionalEventListener.class) || m.isAnnotatedWith(EventListener.class))
                .filter(m -> m.getRawParameterTypes().stream().anyMatch(events::contains)).toList();
        assertThat(listeners).isNotEmpty().allSatisfy(listener -> {
            boolean standard = listener.isAnnotatedWith(Async.class) && listener.isAnnotatedWith(TransactionalEventListener.class)
                    && listener.getAnnotationOfType(TransactionalEventListener.class).phase() == TransactionPhase.AFTER_COMMIT;
            assertThat(standard).as(listener.getFullName())
                    .isEqualTo(!SAME_TRANSACTION.contains(listener.getRawParameterTypes().getFirst().getName()));
        });
    }

    @Test
    @DisplayName("Todos están en docs/domain-events.md")
    void documentados() throws IOException {
        List<String> documented = Files.readAllLines(Path.of("docs/domain-events.md")).stream()
                .filter(line -> line.startsWith("| `")).map(line -> line.split("`")[1]).toList();
        assertThat(events).extracting(JavaClass::getSimpleName).containsExactlyInAnyOrderElementsOf(documented);
    }
}
