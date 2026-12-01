package dictionary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Dictionary;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-client", matchIfMissing = true)
public class JdbcClientDictionaryDao implements DictionaryDao {

    private final JdbcClient jdbc;

    public JdbcClientDictionaryDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Dictionary dictionary) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO dictionaries (name, source_language_id, target_language_id) VALUES (:name, :source_language_id, :target_language_id)")
                .param("name", dictionary.getName())
                .param("source_language_id", dictionary.getSourceLanguageId())
                .param("target_language_id", dictionary.getTargetLanguageId())
                .update(keyHolder, "id");
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Dictionary> read(Long id) {
        return jdbc.sql("SELECT id, name, source_language_id, target_language_id FROM dictionaries WHERE id = :id")
                .param("id", id)
                .query(RowMappers.DICTIONARY)
                .optional();
    }

    @Override
    public List<Dictionary> findAll() {
        return jdbc.sql("SELECT id, name, source_language_id, target_language_id FROM dictionaries ORDER BY id")
                .query(RowMappers.DICTIONARY)
                .list();
    }

    @Override
    public boolean update(Dictionary dictionary) {
        return jdbc.sql("UPDATE dictionaries SET name = :name, source_language_id = :source_language_id, target_language_id = :target_language_id WHERE id = :id")
                .param("name", dictionary.getName())
                .param("source_language_id", dictionary.getSourceLanguageId())
                .param("target_language_id", dictionary.getTargetLanguageId())
                .param("id", dictionary.getId())
                .update() > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.sql("DELETE FROM dictionaries WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }

    @Override
    public Optional<Dictionary> findByLanguages(Long sourceLanguageId, Long targetLanguageId) {
        return jdbc.sql("SELECT id, name, source_language_id, target_language_id FROM dictionaries WHERE source_language_id = :source AND target_language_id = :target")
                .param("source", sourceLanguageId)
                .param("target", targetLanguageId)
                .query(RowMappers.DICTIONARY)
                .optional();
    }

    @Override
    public boolean existsByLanguageId(Long languageId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM dictionaries WHERE source_language_id = :source OR target_language_id = :target)")
                .param("source", languageId)
                .param("target", languageId)
                .query(Boolean.class)
                .single();
    }
}
