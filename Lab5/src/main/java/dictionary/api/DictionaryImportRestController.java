package dictionary.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dictionary.api.dto.ImportRequest;
import dictionary.api.dto.ImportResponse;
import dictionary.api.dto.TranslationResponse;
import dictionary.service.DictionaryImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/dictionaries")
@Tag(name = "Словники", description = "Операції з ресурсом dictionaries")
public class DictionaryImportRestController {

    private final DictionaryImportService importService;

    public DictionaryImportRestController(DictionaryImportService importService) {
        this.importService = importService;
    }

    @PostMapping(value = "/{id}/entries", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Пакетний імпорт статей у словник",
            description = "Транзакційна операція: створює відсутні слова та переклади для всіх статей пакета. "
                    + "Наявні слова використовуються повторно. За будь-якої помилки не зберігається нічого.")
    @ApiResponse(responseCode = "201", description = "Усі статті збережено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON або ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Словник не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Такий переклад уже існує; увесь пакет відкочено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порожні або задовгі дані; увесь пакет відкочено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ImportResponse importEntries(
            @Parameter(description = "ID словника", example = "1") @PathVariable Long id,
            @RequestBody ImportRequest request) {
        List<DictionaryImportService.Entry> entries = request.entries() == null ? null : request.entries().stream()
                .map(e -> e == null ? null : new DictionaryImportService.Entry(e.source(), e.targets()))
                .toList();
        DictionaryImportService.ImportResult result = importService.importEntries(id, entries);
        return new ImportResponse(result.dictionaryId(), result.wordsCreated(),
                result.translations().stream().map(TranslationResponse::from).toList());
    }
}
