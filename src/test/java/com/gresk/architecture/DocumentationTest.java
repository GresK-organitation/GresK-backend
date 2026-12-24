package com.gresk.architecture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Lo que la documentación da por hecho sigue existiendo en el código. */
class DocumentationTest {

    private static final Path FEATURES = Path.of("docs/features");
    private static final Path MODULES = Path.of("src/main/java/com/gresk/modules");

    private static final Pattern ROUTE_ROW = Pattern.compile("^\\| `(GET|POST|PUT|PATCH|DELETE) (/[^`\\s]*)`", Pattern.MULTILINE);
    private static final Pattern ERROR_ROW = Pattern.compile("^\\| `([A-Z][A-Z_]+)` \\| \\d{3} \\|", Pattern.MULTILINE);
    private static final Pattern LINK = Pattern.compile("(?:]\\(|src=\")([^)\"\\s]+)[)\"]");
    private static final Pattern HEADING = Pattern.compile("^#{1,6} (.+)$", Pattern.MULTILINE);
    private static final Pattern CODE_BLOCK = Pattern.compile("^ *```.*?^ *```", Pattern.MULTILINE | Pattern.DOTALL);

    @Test
    @DisplayName("Cada ruta de docs/features es un endpoint")
    void rutas() throws IOException {
        Set<String> endpoints = endpoints();
        assertAllExist(ROUTE_ROW, row -> row.group(1) + " /api/v1" + withoutNames(row.group(2)), endpoints);
    }

    @Test
    @DisplayName("Cada código de error de docs/features lo devuelve el código")
    void codigosDeError() throws IOException {
        String source;
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            source = files.filter(file -> file.toString().endsWith(".java")).map(DocumentationTest::read).collect(Collectors.joining());
        }
        Set<String> codes = Pattern.compile("\"([A-Z][A-Z_]+)\"").matcher(source).results().map(match -> match.group(1)).collect(Collectors.toSet());
        assertAllExist(ERROR_ROW, row -> row.group(1), codes);
    }

    @Test
    @DisplayName("Cada módulo está en docs/modules.md y tiene su README")
    void modulos() throws IOException {
        String index = Files.readString(Path.of("docs/modules.md"));
        try (Stream<Path> modules = Files.list(MODULES)) {
            assertThat(modules.filter(Files::isDirectory)).isNotEmpty().allSatisfy(module -> {
                assertThat(module.resolve("README.md")).exists();
                assertThat(index).contains("| [`" + module.getFileName() + "`](");
            });
        }
    }

    @Test
    @DisplayName("Los enlaces entre documentos llevan a un fichero y a un apartado que existen")
    void enlaces() throws IOException {
        Set<String> broken = new TreeSet<>();
        for (Path document : documents()) {
            LINK.matcher(withoutCode(read(document))).results().map(match -> match.group(1))
                    .filter(link -> !link.matches("(?i)[a-z]+:.*"))
                    .filter(link -> !resolves(document, link))
                    .forEach(link -> broken.add(document + " -> " + link));
        }
        assertThat(broken).isEmpty();
    }

    private static void assertAllExist(Pattern row, Function<Matcher, String> value, Set<String> known) throws IOException {
        Set<String> missing = new TreeSet<>();
        int[] rows = {0};
        try (Stream<Path> pages = Files.list(FEATURES)) {
            Consumer<Path> check = page -> {
                Matcher matcher = row.matcher(read(page));
                while (matcher.find()) {
                    rows[0]++;
                    if (!known.contains(value.apply(matcher))) {
                        missing.add(page.getFileName() + ": " + value.apply(matcher));
                    }
                }
            };
            pages.forEach(check);
        }
        assertThat(rows[0]).as("filas leídas").isGreaterThan(50);
        assertThat(missing).isEmpty();
    }

    private static Set<String> endpoints() {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        Set<String> endpoints = new TreeSet<>();
        scanner.findCandidateComponents("com.gresk").forEach(bean -> {
            Class<?> controller = ClassUtils.resolveClassName(bean.getBeanClassName(), null);
            RequestMapping base = AnnotatedElementUtils.findMergedAnnotation(controller, RequestMapping.class);
            for (Method method : controller.getDeclaredMethods()) {
                RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
                if (mapping == null) {
                    continue;
                }
                for (String prefix : pathsOf(base)) {
                    for (String path : pathsOf(mapping)) {
                        Stream.of(mapping.method()).forEach(verb -> endpoints.add(verb + " " + withoutNames(prefix + path)));
                    }
                }
            }
        });
        return endpoints;
    }

    private static List<String> pathsOf(RequestMapping mapping) {
        return mapping == null || mapping.path().length == 0 ? List.of("") : List.of(mapping.path());
    }

    /** {@code /events/{eventId}} y {@code /events/{id}} son la misma ruta. */
    private static String withoutNames(String path) {
        return path.replaceAll("\\{[^}]+}", "{}");
    }

    private static List<Path> documents() throws IOException {
        try (Stream<Path> root = Files.list(Path.of("")); Stream<Path> docs = Files.walk(Path.of("docs")); Stream<Path> modules = Files.walk(MODULES)) {
            return Stream.of(root, docs, modules).flatMap(files -> files).filter(file -> file.toString().endsWith(".md")).toList();
        }
    }

    private static boolean resolves(Path document, String link) {
        String[] parts = URLDecoder.decode(link.replace("+", "%2B"), StandardCharsets.UTF_8).split("#", 2);
        Path target = parts[0].isEmpty() ? document : document.toAbsolutePath().getParent().resolve(parts[0]).normalize();
        if (!Files.exists(target)) {
            return false;
        }
        return parts.length == 1 || !target.toString().endsWith(".md") || anchors(target).contains(parts[1]);
    }

    /** Los que genera GitHub: minúsculas, sin signos y con guiones en vez de espacios. */
    private static Set<String> anchors(Path document) {
        return HEADING.matcher(CODE_BLOCK.matcher(read(document)).replaceAll("")).results()
                .map(match -> match.group(1).strip().toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-'))
                .collect(Collectors.toSet());
    }

    private static String withoutCode(String text) {
        return CODE_BLOCK.matcher(text).replaceAll("").replaceAll("`[^`\\n]*`", "");
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
