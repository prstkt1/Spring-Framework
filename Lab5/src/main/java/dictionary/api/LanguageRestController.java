package dictionary.api;

import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dictionary.api.dto.LanguageRequest;
import dictionary.api.dto.LanguageResponse;
import dictionary.service.LanguageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/languages")
@Tag(name = "Мови", description = "Операції з ресурсом languages")
public class LanguageRestController {

    private final LanguageService languageService;

    public LanguageRestController(LanguageService languageService) {
        this.languageService = languageService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Список мов",
            description = "Повертає всі ресурси колекції languages, впорядковані за ID.")
    @ApiResponse(responseCode = "200", description = "Список отримано", useReturnTypeSchema = true)
    public List<LanguageResponse> list() {
        return languageService.findAll().stream().map(LanguageResponse::from).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Отримати мову за ID",
            description = "Повертає один ресурс колекції languages за його ідентифікатором.")
    @ApiResponse(responseCode = "200", description = "Ресурс знайдено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public LanguageResponse get(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        return LanguageResponse.from(languageService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Створити мову",
            description = "Створює новий ресурс у колекції languages. Адреса створеного ресурсу повертається в заголовку Location.")
    @ApiResponse(responseCode = "201", description = "Ресурс створено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Мова з таким кодом уже існує",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<LanguageResponse> create(@RequestBody LanguageRequest request) {
        LanguageResponse created = LanguageResponse.from(languageService.create(request.code(), request.name()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Повністю оновити мову",
            description = "Замінює всі змінювані поля наявного ресурсу. Усі поля тіла запиту обовʼязкові. Новий ресурс не створюється.")
    @ApiResponse(responseCode = "200", description = "Ресурс оновлено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON або ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Мову з таким кодом уже має інший ресурс",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public LanguageResponse replace(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id,
            @RequestBody LanguageRequest request) {
        return LanguageResponse.from(languageService.update(id, request.code(), request.name()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити мову",
            description = "Видаляє мову. Операція заборонена, якщо мову використовують слова або словники.")
    @ApiResponse(responseCode = "204", description = "Ресурс видалено")
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Мову використовують слова або словники",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        languageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
