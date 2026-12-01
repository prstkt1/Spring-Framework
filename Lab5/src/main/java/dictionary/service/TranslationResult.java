package dictionary.service;

import java.util.List;

import dictionary.model.Dictionary;


public class TranslationResult {

    private final String query;
    private final Dictionary dictionary;
    private final List<String> translations;

    public TranslationResult(String query, Dictionary dictionary, List<String> translations) {
        this.query = query;
        this.dictionary = dictionary;
        this.translations = translations;
    }

    public String getQuery() {
        return query;
    }

    public Dictionary getDictionary() {
        return dictionary;
    }

    public List<String> getTranslations() {
        return translations;
    }

    public boolean isFound() {
        return !translations.isEmpty();
    }
}
