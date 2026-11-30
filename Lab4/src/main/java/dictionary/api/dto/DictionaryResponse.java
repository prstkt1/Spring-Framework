package dictionary.api.dto;

import dictionary.model.Dictionary;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Представлення ресурсу «Dictionary»")
public record DictionaryResponse(
        @Schema(description = "Ідентифікатор", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(description = "Назва словника", example = "Українсько-англійський", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "ID мови джерела", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long sourceLanguageId,
        @Schema(description = "ID мови перекладу, відмінний від мови джерела", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Long targetLanguageId) {

    public static DictionaryResponse from(Dictionary entity) {
        return new DictionaryResponse(entity.getId(), entity.getName(), entity.getSourceLanguageId(), entity.getTargetLanguageId());
    }
}
