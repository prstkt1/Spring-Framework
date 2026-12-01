package dictionary.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Дані для створення або повної заміни ресурсу «Language»")
public record LanguageRequest(
        @Schema(description = "Код мови, унікальний", example = "uk", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,
        @Schema(description = "Назва мови", example = "Українська", requiredMode = Schema.RequiredMode.REQUIRED)
        String name) {
}
