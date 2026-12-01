package dictionary.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Дані для створення або повної заміни ресурсу «Dictionary»")
public record DictionaryRequest(
        @Schema(description = "Назва словника", example = "Українсько-англійський", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "ID мови джерела", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long sourceLanguageId,
        @Schema(description = "ID мови перекладу, відмінний від мови джерела", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Long targetLanguageId) {
}
