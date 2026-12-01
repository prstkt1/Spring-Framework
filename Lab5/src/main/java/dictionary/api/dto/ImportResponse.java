package dictionary.api.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Результат імпорту")
public record ImportResponse(
        @Schema(description = "ID словника", example = "1")
        Long dictionaryId,
        @Schema(description = "Скільки нових слів створено", example = "2")
        int wordsCreated,
        @Schema(description = "Створені переклади")
        List<TranslationResponse> translations) {
}
