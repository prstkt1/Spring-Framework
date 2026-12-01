package dictionary.api.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Словникова стаття: слово та його переклади")
public record ImportEntry(
        @Schema(description = "Слово мовою джерела словника", example = "кіт", requiredMode = Schema.RequiredMode.REQUIRED)
        String source,
        @ArraySchema(arraySchema = @Schema(description = "Переклади мовою перекладу словника, щонайменше один",
                requiredMode = Schema.RequiredMode.REQUIRED), schema = @Schema(example = "cat"))
        List<String> targets) {
}
