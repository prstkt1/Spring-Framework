package dictionary.api.dto;

import dictionary.model.Word;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Представлення ресурсу «Word»")
public record WordResponse(
        @Schema(description = "Ідентифікатор", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(description = "Текст слова; нормалізується (нижній регістр, зайві пробіли прибираються)", example = "кіт", requiredMode = Schema.RequiredMode.REQUIRED)
        String text,
        @Schema(description = "ID мови слова", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long languageId) {

    public static WordResponse from(Word entity) {
        return new WordResponse(entity.getId(), entity.getText(), entity.getLanguageId());
    }
}
