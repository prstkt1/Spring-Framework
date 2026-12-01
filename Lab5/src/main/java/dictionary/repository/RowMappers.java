package dictionary.repository;


import org.springframework.jdbc.core.RowMapper;

import dictionary.model.Dictionary;
import dictionary.model.Language;
import dictionary.model.Translation;
import dictionary.model.Word;

final class RowMappers {

    static final RowMapper<Language> LANGUAGE = (rs, rowNum) -> {
        Language language = new Language(rs.getString("code"), rs.getString("name"));
        language.setId(rs.getLong("id"));
        return language;
    };

    static final RowMapper<Dictionary> DICTIONARY = (rs, rowNum) -> {
        Dictionary dictionary = new Dictionary(rs.getString("name"),
                rs.getLong("source_language_id"), rs.getLong("target_language_id"));
        dictionary.setId(rs.getLong("id"));
        return dictionary;
    };

    static final RowMapper<Word> WORD = (rs, rowNum) -> {
        Word word = new Word(rs.getString("text"), rs.getLong("language_id"));
        word.setId(rs.getLong("id"));
        return word;
    };

    static final RowMapper<Translation> TRANSLATION = (rs, rowNum) -> {
        Translation translation = new Translation(rs.getLong("dictionary_id"),
                rs.getLong("source_word_id"), rs.getLong("target_word_id"));
        translation.setId(rs.getLong("id"));
        return translation;
    };

    private RowMappers() {
    }
}
