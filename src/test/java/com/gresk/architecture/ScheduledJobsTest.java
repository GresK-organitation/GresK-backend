package com.gresk.architecture;

import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Con varias instancias del backend, un job sin bloqueo se ejecutaría una vez por instancia. */
class ScheduledJobsTest {

    private final List<JavaMethod> jobs = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.gresk").stream()
            .flatMap(c -> c.getMethods().stream())
            .filter(m -> m.isAnnotatedWith(Scheduled.class))
            .toList();

    @Test
    void todosLosJobsTienenUnBloqueoConNombrePropio() {
        assertThat(jobs).isNotEmpty().allMatch(m -> m.isAnnotatedWith(SchedulerLock.class));
        assertThat(jobs).extracting(m -> m.getAnnotationOfType(SchedulerLock.class).name())
                .doesNotHaveDuplicates()
                .allMatch(name -> name.length() <= 64, "cabe en shedlock.name");
        assertThat(jobs).allMatch(m -> !m.getAnnotationOfType(SchedulerLock.class).lockAtMostFor().isEmpty());
    }

    @Test
    void losJobsConHoraFijaUsanLaHoraDeMadrid() {
        assertThat(jobs)
                .filteredOn(m -> !m.getAnnotationOfType(Scheduled.class).cron().isEmpty())
                .isNotEmpty()
                .allMatch(m -> m.getAnnotationOfType(Scheduled.class).zone().equals("Europe/Madrid"));
    }

    @Test
    void todosLosJobsEstanDocumentados() throws IOException {
        List<String> documented = Files.readAllLines(Path.of("docs/scheduled-jobs.md")).stream()
                .filter(line -> line.startsWith("| `")).map(line -> line.split("`")[1]).toList();
        assertThat(jobs).extracting(m -> m.getAnnotationOfType(SchedulerLock.class).name()).containsExactlyInAnyOrderElementsOf(documented);
    }
}
