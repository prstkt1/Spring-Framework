package dictionary.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Дані для створення або повної заміни ресурсу «Word»")
public record WordRequest(
        @Schema(description = "Текст слова; нормалізується (нижній регістр, зайві пробіли прибираються)", example = "кіт", requiredMode = Schema.RequiredMode.REQUIRED)
        String text,
        @Schema(description = "ID мови слова", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long languageId) {
}
