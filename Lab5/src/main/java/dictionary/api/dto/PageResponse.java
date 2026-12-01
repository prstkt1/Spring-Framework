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

    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) ((totalElements + size - 1) / size);
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }
}
