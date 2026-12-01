package dictionary.api.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Пакет статей для імпорту в словник")
public record ImportRequest(
        @Schema(description = "Непорожній список статей", requiredMode = Schema.RequiredMode.REQUIRED)
        List<ImportEntry> entries) {
}
