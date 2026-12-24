package com.gresk.modules.trends.infrastructure.web;

import com.gresk.modules.trends.application.port.in.ListPublishedChroniclesUseCase;
import com.gresk.modules.trends.infrastructure.web.dto.ChronicleResponse;
import com.gresk.modules.trends.infrastructure.web.mapper.TrendsWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tendencias/chronicles")
@Tag(name = "Crónicas", description = "Lo que publican los medios musicales sobre conciertos")
@RequiredArgsConstructor
public class ChronicleController {

    private final ListPublishedChroniclesUseCase listPublishedChronicles;
    private final TrendsWebMapper mapper;

    @GetMapping
    @Operation(summary = "Crónicas publicadas", description = "La más reciente primero. Público. Trae un extracto: el artículo se lee en su medio.")
    @ApiResponse(responseCode = "200", description = "Una página de crónicas")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<ChronicleResponse> list(@RequestParam(defaultValue = "0") int page,
                                                @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listPublishedChronicles.execute(PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
