package dictionary.util;

import dictionary.exception.BusinessException;

public final class Validation {

    private Validation() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("Поле «" + fieldName + "» обов'язкове");
        }
        return value.trim();
    }

    /** Обмеження довжини відповідає розміру стовпця в БД. */
    public static String requireText(String value, String fieldName, int maxLength) {
        String text = requireText(value, fieldName);
        if (text.length() > maxLength) {
            throw new BusinessException("Поле «" + fieldName + "» не може бути довшим за " + maxLength + " символів");
        }
        return text;
    }

    public static Long requireId(Long value, String fieldName) {
        if (value == null) {
            throw new BusinessException("Оберіть значення поля «" + fieldName + "»");
        }
        return value;
    }
}
