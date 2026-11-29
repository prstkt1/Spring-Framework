package dictionary.component;

import java.util.Locale;

import org.springframework.stereotype.Component;


@Component
public class WordNormalizer {

    public String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
