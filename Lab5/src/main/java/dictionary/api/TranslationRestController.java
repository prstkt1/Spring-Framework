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

import dictionary.api.dto.TranslationRequest;
import dictionary.api.dto.TranslationResponse;
import dictionary.service.TranslationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/translations")
@Tag(name = "Переклади", description = "Операції з ресурсом translations")
public class TranslationRestController {

    private final TranslationService translationService;

    public TranslationRestController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Список перекладів",
            description = "Повертає всі ресурси колекції translations, впорядковані за ID.")
    @ApiResponse(responseCode = "200", description = "Список отримано", useReturnTypeSchema = true)
    public List<TranslationResponse> list() {
        return translationService.findAll().stream().map(TranslationResponse::from).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Отримати переклад за ID",
            description = "Повертає один ресурс колекції translations за його ідентифікатором.")
    @ApiResponse(responseCode = "200", description = "Ресурс знайдено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public TranslationResponse get(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        return TranslationResponse.from(translationService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Створити переклад",
            description = "Створює новий ресурс у колекції translations. Адреса створеного ресурсу повертається в заголовку Location.")
    @ApiResponse(responseCode = "201", description = "Ресурс створено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Такий переклад уже існує",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<TranslationResponse> create(@RequestBody TranslationRequest request) {
        TranslationResponse created = TranslationResponse.from(translationService.create(request.dictionaryId(), request.sourceWordId(), request.targetWordId()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Повністю оновити переклад",
            description = "Замінює всі змінювані поля наявного ресурсу. Усі поля тіла запиту обовʼязкові. Новий ресурс не створюється.")
    @ApiResponse(responseCode = "200", description = "Ресурс оновлено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON або ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Такий переклад уже існує",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public TranslationResponse replace(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id,
            @RequestBody TranslationRequest request) {
        return TranslationResponse.from(translationService.update(id, request.dictionaryId(), request.sourceWordId(), request.targetWordId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити переклад",
            description = "Видаляє переклад. Самі слова залишаються.")
    @ApiResponse(responseCode = "204", description = "Ресурс видалено")
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        translationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
