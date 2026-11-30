package dictionary.api.dto;

import dictionary.model.Translation;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Представлення ресурсу «Translation»")
public record TranslationResponse(
        @Schema(description = "Ідентифікатор", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(description = "ID словника", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long dictionaryId,
        @Schema(description = "ID слова мовою джерела словника", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long sourceWordId,
        @Schema(description = "ID слова мовою перекладу словника", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        Long targetWordId) {

    public static TranslationResponse from(Translation entity) {
        return new TranslationResponse(entity.getId(), entity.getDictionaryId(), entity.getSourceWordId(), entity.getTargetWordId());
    }
}
