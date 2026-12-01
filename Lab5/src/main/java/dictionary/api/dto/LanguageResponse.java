package dictionary.api.dto;

import dictionary.model.Language;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Представлення ресурсу «Language»")
public record LanguageResponse(
        @Schema(description = "Ідентифікатор", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(description = "Код мови, унікальний", example = "uk", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,
        @Schema(description = "Назва мови", example = "Українська", requiredMode = Schema.RequiredMode.REQUIRED)
        String name) {

    public static LanguageResponse from(Language entity) {
        return new LanguageResponse(entity.getId(), entity.getCode(), entity.getName());
    }
}
