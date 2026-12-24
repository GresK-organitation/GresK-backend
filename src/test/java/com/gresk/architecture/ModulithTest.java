package com.gresk.architecture;

import com.gresk.GreskBackendApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.DependencyDepth;
import org.springframework.modulith.core.DependencyType;
import org.springframework.modulith.docs.Documenter;
import org.springframework.modulith.docs.Documenter.DiagramOptions;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Los límites entre módulos: cada {@code package-info.java} dice qué {@code api} puede usar, y no puede haber ciclos.
 *
 * <p>También comprueba que los diagramas de {@code docs/modules} están al día. Para volver a generarlos:
 * {@code ./mvnw test -Dtest=ModulithTest -Dgresk.docs.update=true}
 */
class ModulithTest {

    private static final Path DOCS = Path.of("docs/modules");
    private static final ApplicationModules MODULES = ApplicationModules.of(GreskBackendApplication.class);

    @Test
    @DisplayName("Cada módulo usa solo la api de los que declara, y no hay ciclos")
    void limitesEntreModulos() {
        MODULES.verify();
    }

    @Test
    @DisplayName("Cada carpeta de modules es un módulo declarado")
    void todosLosModulosEstanDeclarados() throws IOException {
        try (Stream<Path> folders = Files.list(Path.of("src/main/java/com/gresk/modules"))) {
            Set<String> expected = folders.filter(Files::isDirectory).map(folder -> folder.getFileName().toString())
                    .collect(Collectors.toCollection(TreeSet::new));
            expected.add("shared");
            assertThat(MODULES.stream().map(ModulithTest::id)).containsExactlyInAnyOrderElementsOf(expected);
        }
    }

    @Test
    @DisplayName("Los diagramas de docs/modules están al día")
    void documentacionAlDia(@TempDir Path generated) throws IOException {
        DiagramOptions options = DiagramOptions.defaults().withDependencyDepth(DependencyDepth.IMMEDIATE)
                .withExclusions(module -> id(module).equals("shared")).withDefaultDisplayName(ModulithTest::id);
        new Documenter(MODULES, generated.toString()).writeModulesAsPlantUml(options).writeIndividualModulesAsPlantUml(options);
        Files.writeString(generated.resolve("graph.md"), graph());

        Files.delete(generated.resolve("module-shared.puml"));

        Map<String, String> fresh = read(generated);
        fresh.replaceAll((name, text) -> name.endsWith(".puml") ? sorted(text) : text);
        if (Boolean.getBoolean("gresk.docs.update")) {
            for (String stale : read(DOCS).keySet()) Files.delete(DOCS.resolve(stale));
            for (var file : fresh.entrySet()) Files.writeString(DOCS.resolve(file.getKey()), file.getValue());
        }
        assertThat(read(DOCS)).as("Han cambiado las dependencias entre módulos: ./mvnw test -Dtest=ModulithTest -Dgresk.docs.update=true")
                .isEqualTo(fresh);
    }

    /** {@code Documenter} escribe los componentes y las flechas en un orden distinto cada vez. */
    private static String sorted(String diagram) {
        List<String> result = new ArrayList<>();
        List<String> block = new ArrayList<>();
        for (String line : diagram.lines().toList()) {
            if (line.stripLeading().startsWith("Component(") || line.startsWith("Rel(")) {
                block.add(line);
                continue;
            }
            block.stream().sorted().forEach(result::add);
            block.clear();
            result.add(line);
        }
        block.stream().sorted().forEach(result::add);
        return String.join("\n", result) + "\n";
    }

    /** El grafo en Mermaid, que GitHub dibuja, y por capas: cada módulo solo usa los de capas anteriores. */
    private static String graph() {
        Map<String, Set<String>> uses = new TreeMap<>();
        Map<String, Set<String>> listens = new TreeMap<>();
        MODULES.stream().filter(module -> !id(module).equals("shared")).forEach(module -> {
            uses.put(id(module), targets(module));
            listens.put(id(module), targets(module, DependencyType.EVENT_LISTENER));
        });

        StringBuilder text = new StringBuilder("""
                # Dependencias entre módulos

                Generado por `ModulithTest`: no lo edites a mano. Una flecha continua es una llamada a la `api`; una discontinua, un evento que se escucha.
                `shared` no aparece: lo usan todos.

                ## Por capas

                Cada módulo solo usa módulos de capas anteriores, así que no hay ciclos.

                | Capa | Módulos |
                |---|---|
                """);
        Set<String> placed = new TreeSet<>();
        for (int layer = 0; placed.size() < uses.size(); layer++) {
            List<String> next = uses.keySet().stream().filter(module -> !placed.contains(module) && placed.containsAll(uses.get(module))).toList();
            assertThat(next).as("Hay un ciclo entre los módulos que quedan").isNotEmpty();
            text.append("| ").append(layer).append(" | ").append(code(next)).append(" |\n");
            placed.addAll(next);
        }

        text.append("\n## Grafo\n\n```mermaid\nflowchart BT\n");
        uses.keySet().forEach(module -> text.append("    ").append(module).append('\n'));
        uses.forEach((module, targets) -> targets.forEach(target -> text.append("    ").append(module)
                .append(listens.get(module).contains(target) ? " -.-> " : " --> ").append(target).append('\n')));

        text.append("```\n\n## Módulo a módulo\n\n| Módulo | Usa | Lo usan |\n|---|---|---|\n");
        uses.forEach((module, targets) -> text.append("| `").append(module).append("` | ").append(code(targets)).append(" | ")
                .append(code(uses.keySet().stream().filter(other -> uses.get(other).contains(module)).toList())).append(" |\n"));
        return text.toString();
    }

    private static String code(Iterable<String> modules) {
        String text = StreamSupport.stream(modules.spliterator(), false).map(module -> "`" + module + "`").collect(Collectors.joining(", "));
        return text.isEmpty() ? "—" : text;
    }

    private static Set<String> targets(ApplicationModule module, DependencyType... types) {
        return module.getDirectDependencies(MODULES, types).stream().map(dependency -> id(dependency.getTargetModule()))
                .filter(target -> !target.equals("shared")).collect(Collectors.toCollection(TreeSet::new));
    }

    private static String id(ApplicationModule module) {
        return module.getIdentifier().toString();
    }

    /** Los ficheros generados de una carpeta. {@code README.md} se escribe a mano. */
    private static Map<String, String> read(Path folder) throws IOException {
        Function<Path, String> content = file -> {
            try {
                return Files.readString(file);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> !file.endsWith("README.md"))
                    .collect(Collectors.toMap(file -> file.getFileName().toString(), content, (a, b) -> a, TreeMap::new));
        }
    }
}
