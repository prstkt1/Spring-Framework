package dictionary.api;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.databind.JsonNode;

import dictionary.api.dto.PageResponse;
import dictionary.api.dto.WordRequest;
import dictionary.api.dto.WordResponse;
import dictionary.model.Word;
import dictionary.service.WordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.ExampleObject;

@RestController
@RequestMapping("/api/v1/words")
@Tag(name = "Слова", description = "Операції з ресурсом words")
public class WordRestController {

    private static final int MAX_PAGE_SIZE = 100;

    private final WordService wordService;
    private final PatchSupport patchSupport;

    public WordRestController(WordService wordService, PatchSupport patchSupport) {
        this.wordService = wordService;
        this.patchSupport = patchSupport;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Список слів з фільтрацією та пагінацією",
            description = "Повертає сторінку слів. Фільтри languageId і text необовʼязкові та поєднуються через AND. text шукає підрядок без урахування регістру. Сторінка за межами результатів повертає порожній content.")
    @ApiResponse(responseCode = "200", description = "Сторінку сформовано", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректні page, size, sort або тип параметра",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public PageResponse<WordResponse> list(
            @Parameter(description = "Фільтр за ID мови") @RequestParam(required = false) Long languageId,
            @Parameter(description = "Фільтр за частиною тексту") @RequestParam(required = false) String text,
            @Parameter(description = "Номер сторінки, з 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Розмір сторінки, 1-100") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Сортування: поле (id або text) і напрямок (asc або desc)", example = "text,asc")
            @RequestParam(defaultValue = "id,asc") String sort) {
        if (page < 0) {
            throw new InvalidRequestException("page не може бути від'ємним");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("size має бути від 1 до " + MAX_PAGE_SIZE);
        }
        Comparator<Word> order = comparator(sort);
        String needle = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        List<WordResponse> found = wordService.findAll().stream()
                .filter(w -> languageId == null || w.getLanguageId().equals(languageId))
                .filter(w -> w.getText().contains(needle))
                .sorted(order)
                .map(WordResponse::from)
                .toList();
        return PageResponse.of(found, page, size);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Отримати слово за ID",
            description = "Повертає один ресурс колекції words за його ідентифікатором.")
    @ApiResponse(responseCode = "200", description = "Ресурс знайдено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public WordResponse get(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        return WordResponse.from(wordService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Створити слово",
            description = "Створює новий ресурс у колекції words. Адреса створеного ресурсу повертається в заголовку Location.")
    @ApiResponse(responseCode = "201", description = "Ресурс створено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Таке слово вже є в цій мові",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<WordResponse> create(@RequestBody WordRequest request) {
        WordResponse created = WordResponse.from(wordService.create(request.text(), request.languageId()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Повністю оновити слово",
            description = "Замінює всі змінювані поля наявного ресурсу. Усі поля тіла запиту обовʼязкові. Новий ресурс не створюється.")
    @ApiResponse(responseCode = "200", description = "Ресурс оновлено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON або ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Дублікат слова або зміна мови слова, що має переклади",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Content-Type не application/json",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Порушено правила перевірки даних",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public WordResponse replace(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id,
            @RequestBody WordRequest request) {
        return WordResponse.from(wordService.update(id, request.text(), request.languageId()));
    }

    @PatchMapping(value = "/{id}", consumes = {PatchSupport.MERGE_PATCH, PatchSupport.JSON_PATCH},
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Частково оновити слово",
            description = "Формат визначає Content-Type: application/merge-patch+json (RFC 7386) або application/json-patch+json (RFC 6902: add, remove, replace, move, copy, test). Змінювані поля: text, languageId, обидва обовʼязкові в результаті. Операції JSON Patch застосовуються атомарно.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, description = "Документ часткового оновлення",
            content = {
                    @Content(mediaType = PatchSupport.MERGE_PATCH, schema = @Schema(type = "object"),
                            examples = @ExampleObject(value = "{\"text\": \"котик\"}")),
                    @Content(mediaType = PatchSupport.JSON_PATCH, array = @ArraySchema(schema = @Schema(type = "object")),
                            examples = @ExampleObject(value = "[{\"op\": \"replace\", \"path\": \"/text\", \"value\": \"котик\"}]"))
            })
    @ApiResponse(responseCode = "200", description = "Ресурс оновлено", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некоректний JSON, формат патча або ID",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Операцію JSON Patch неможливо застосувати (зокрема невдалий test), дублікат слова або зміна мови слова з перекладами",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Непідтримуваний Content-Type",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Результат патча не проходить перевірку",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public WordResponse patch(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id,
            @RequestBody JsonNode patch,
            @Parameter(hidden = true) @RequestHeader("Content-Type") MediaType contentType) {
        Word word = wordService.getById(id);
        WordRequest current = new WordRequest(word.getText(), word.getLanguageId());
        WordRequest changed = patchSupport.apply(current, patch, contentType, WordRequest.class);
        return WordResponse.from(wordService.update(id, changed.text(), changed.languageId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити слово",
            description = "Видаляє слово разом з усіма перекладами, у яких воно бере участь.")
    @ApiResponse(responseCode = "204", description = "Ресурс видалено")
    @ApiResponse(responseCode = "400", description = "ID не є цілим числом",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не знайдено",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Ідентифікатор ресурсу", example = "1") @PathVariable Long id) {
        wordService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static Comparator<Word> comparator(String sort) {
        if (!sort.matches("(id|text)(,(asc|desc))?")) {
            throw new InvalidRequestException("sort має вигляд поле[,напрямок]: id|text, asc|desc");
        }
        Comparator<Word> order = sort.startsWith("text")
                ? Comparator.comparing(Word::getText).thenComparing(Word::getId)
                : Comparator.comparing(Word::getId);
        return sort.endsWith(",desc") ? order.reversed() : order;
    }
}
