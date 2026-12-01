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

import dictionary.api.dto.DictionaryRequest;
import dictionary.api.dto.DictionaryResponse;
import dictionary.service.DictionaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/dictionaries")
@Tag(name = "Словники", description = "Операції з ресурсом dictionaries")
public class DictionaryRestController {

    private final DictionaryService dictionaryService;

    public DictionaryRestController(DictionaryService dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Список словників",
            description = "Повертає всі ресурси колекції dictionaries, впорядковані за ID.")
    @ApiResponse(responseCode = "200", description = "Список отримано", useReturnTypeSchema = true)
    public List<DictionaryResponse> list() {
        return dictionaryService.findAll().stream().map(DictionaryResponse::from).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Отримати словник за ID",
            description = "Повертає один ресурс колекції dictionaries за його ідентифікатором.")
    @ApiResponse(responseCode = "200", description = "Ресурс знайдено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public DictionaryResponse get(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        return DictionaryResponse.from(dictionaryService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Створити словник",
            description = "Створює новий ресурс у колекції dictionaries. Адреса створеного ресурсу повертається в заголовку Location.")
    @ApiResponse(responseCode = "201", description = "Ресурс створено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Словник для цієї пари мов уже існує",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<DictionaryResponse> create(@RequestBody DictionaryRequest request) {
        DictionaryResponse created = DictionaryResponse.from(dictionaryService.create(request.name(), request.sourceLanguageId(), request.targetLanguageId()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Повністю оновити словник",
            description = "Замінює всі змінювані поля наявного ресурсу. Усі поля тіла запиту обовʼязкові. Новий ресурс не створюється.")
    @ApiResponse(responseCode = "200", description = "Ресурс оновлено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON або ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Пара мов зайнята або у словнику з перекладами змінюють мови",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public DictionaryResponse replace(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id,
            @RequestBody DictionaryRequest request) {
        return DictionaryResponse.from(dictionaryService.update(id, request.name(), request.sourceLanguageId(), request.targetLanguageId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити словник",
            description = "Видаляє словник разом з усіма його перекладами.")
    @ApiResponse(responseCode = "204", description = "Ресурс видалено")
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        dictionaryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
