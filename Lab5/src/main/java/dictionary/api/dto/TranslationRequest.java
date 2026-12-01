package dictionary.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Дані для створення або повної заміни ресурсу «Translation»")
public record TranslationRequest(
        @Schema(description = "ID словника", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long dictionaryId,
        @Schema(description = "ID слова мовою джерела словника", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long sourceWordId,
        @Schema(description = "ID слова мовою перекладу словника", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        Long targetWordId) {
}
