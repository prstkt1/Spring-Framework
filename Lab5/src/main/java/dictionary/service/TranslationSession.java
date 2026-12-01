package dictionary.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


public class TranslationSession {

    private final UUID id = UUID.randomUUID();
    private final LocalDateTime startedAt;
    private String query;
    private String dictionaryName;
    private List<String> translations = List.of();

    public TranslationSession(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public void complete(String query, String dictionaryName, List<String> translations) {
        this.query = query;
        this.dictionaryName = dictionaryName;
        this.translations = List.copyOf(translations);
    }

    public String getShortId() {
        return id.toString().substring(0, 8);
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public String getQuery() {
        return query;
    }

    public String getDictionaryName() {
        return dictionaryName;
    }

    public List<String> getTranslations() {
        return translations;
    }
}
