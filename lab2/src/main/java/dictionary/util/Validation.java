package dictionary.util;

import dictionary.exception.BusinessException;

/** Допоміжні перевірки вхідних даних. */
public final class Validation {

    private Validation() {
    }

    /** Повертає текст без зайвих пробілів по краях або кидає {@link BusinessException}, якщо він порожній. */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("Поле «" + fieldName + "» обов'язкове");
        }
        return value.trim();
    }

    public static Long requireId(Long value, String fieldName) {
        if (value == null) {
            throw new BusinessException("Оберіть значення поля «" + fieldName + "»");
        }
        return value;
    }
}
