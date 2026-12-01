package dictionary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Translation;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-client", matchIfMissing = true)
public class JdbcClientTranslationDao implements TranslationDao {

    private final JdbcClient jdbc;

    public JdbcClientTranslationDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Translation translation) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO translations (dictionary_id, source_word_id, target_word_id) VALUES (:dictionary_id, :source_word_id, :target_word_id)")
                .param("dictionary_id", translation.getDictionaryId())
                .param("source_word_id", translation.getSourceWordId())
                .param("target_word_id", translation.getTargetWordId())
                .update(keyHolder, "id");
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Translation> read(Long id) {
        return jdbc.sql("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations WHERE id = :id")
                .param("id", id)
                .query(RowMappers.TRANSLATION)
                .optional();
    }

    @Override
    public List<Translation> findAll() {
        return jdbc.sql("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations ORDER BY id")
                .query(RowMappers.TRANSLATION)
                .list();
    }

    @Override
    public boolean update(Translation translation) {
        return jdbc.sql("UPDATE translations SET dictionary_id = :dictionary_id, source_word_id = :source_word_id, target_word_id = :target_word_id WHERE id = :id")
                .param("dictionary_id", translation.getDictionaryId())
                .param("source_word_id", translation.getSourceWordId())
                .param("target_word_id", translation.getTargetWordId())
                .param("id", translation.getId())
                .update() > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.sql("DELETE FROM translations WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }

    @Override
    public List<Translation> findByDictionaryIdAndSourceWordId(Long dictionaryId, Long sourceWordId) {
        return jdbc.sql("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations WHERE dictionary_id = :dictionaryId AND source_word_id = :sourceWordId ORDER BY id")
                .param("dictionaryId", dictionaryId)
                .param("sourceWordId", sourceWordId)
                .query(RowMappers.TRANSLATION)
                .list();
    }

    @Override
    public Optional<Translation> findExact(Long dictionaryId, Long sourceWordId, Long targetWordId) {
        return jdbc.sql("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations WHERE dictionary_id = :dictionaryId AND source_word_id = :sourceWordId AND target_word_id = :targetWordId")
                .param("dictionaryId", dictionaryId)
                .param("sourceWordId", sourceWordId)
                .param("targetWordId", targetWordId)
                .query(RowMappers.TRANSLATION)
                .optional();
    }

    @Override
    public boolean existsByDictionaryId(Long dictionaryId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM translations WHERE dictionary_id = :dictionaryId)")
                .param("dictionaryId", dictionaryId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public boolean existsByWordId(Long wordId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM translations WHERE source_word_id = :source OR target_word_id = :target)")
                .param("source", wordId)
                .param("target", wordId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public int deleteByDictionaryId(Long dictionaryId) {
        return jdbc.sql("DELETE FROM translations WHERE dictionary_id = :dictionaryId")
                .param("dictionaryId", dictionaryId)
                .update();
    }

    @Override
    public int deleteByWordId(Long wordId) {
        return jdbc.sql("DELETE FROM translations WHERE source_word_id = :source OR target_word_id = :target")
                .param("source", wordId)
                .param("target", wordId)
                .update();
    }
}
