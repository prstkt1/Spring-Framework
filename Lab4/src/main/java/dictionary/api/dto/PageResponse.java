package dictionary.api.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Одна сторінка результатів")
public record PageResponse<T>(
        @Schema(description = "Елементи сторінки") List<T> content,
        @Schema(description = "Номер сторінки, з 0", example = "0") int page,
        @Schema(description = "Розмір сторінки", example = "10") int size,
        @Schema(description = "Кількість елементів після фільтрації", example = "14") long totalElements,
        @Schema(description = "Кількість сторінок", example = "2") int totalPages) {

    public static <T> PageResponse<T> of(List<T> all, int page, int size) {
        int from = (int) Math.min((long) page * size, all.size());
        int to = Math.min(from + size, all.size());
        int totalPages = (all.size() + size - 1) / size;
        return new PageResponse<>(all.subList(from, to), page, size, all.size(), totalPages);
    }
}
