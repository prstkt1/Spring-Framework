package dictionary.repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Translation;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-template")
public class JdbcTemplateTranslationDao implements TranslationDao {

    private final JdbcTemplate jdbc;

    public JdbcTemplateTranslationDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Translation translation) {
        String sql = "INSERT INTO translations (dictionary_id, source_word_id, target_word_id) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, translation.getDictionaryId());
            ps.setLong(2, translation.getSourceWordId());
            ps.setLong(3, translation.getTargetWordId());
            return ps;
        }, keyHolder);
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Translation> read(Long id) {
        return jdbc.query("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations WHERE id = ?", RowMappers.TRANSLATION, id).stream().findFirst();
    }

    @Override
    public List<Translation> findAll() {
        return jdbc.query("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations ORDER BY id", RowMappers.TRANSLATION);
    }

    @Override
    public boolean update(Translation translation) {
        return jdbc.update("UPDATE translations SET dictionary_id = ?, source_word_id = ?, target_word_id = ? WHERE id = ?",
                translation.getDictionaryId(), translation.getSourceWordId(), translation.getTargetWordId(), translation.getId()) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.update("DELETE FROM translations WHERE id = ?", id) > 0;
    }

    @Override
    public List<Translation> findByDictionaryIdAndSourceWordId(Long dictionaryId, Long sourceWordId) {
        return jdbc.query("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations WHERE dictionary_id = ? AND source_word_id = ? ORDER BY id",
                RowMappers.TRANSLATION, dictionaryId, sourceWordId);
    }

    @Override
    public Optional<Translation> findExact(Long dictionaryId, Long sourceWordId, Long targetWordId) {
        return jdbc.query("SELECT id, dictionary_id, source_word_id, target_word_id FROM translations WHERE dictionary_id = ? AND source_word_id = ? AND target_word_id = ?",
                RowMappers.TRANSLATION, dictionaryId, sourceWordId, targetWordId).stream().findFirst();
    }

    @Override
    public boolean existsByDictionaryId(Long dictionaryId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM translations WHERE dictionary_id = ?)",
                Boolean.class, dictionaryId));
    }

    @Override
    public boolean existsByWordId(Long wordId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM translations WHERE source_word_id = ? OR target_word_id = ?)",
                Boolean.class, wordId, wordId));
    }

    @Override
    public int deleteByDictionaryId(Long dictionaryId) {
        return jdbc.update("DELETE FROM translations WHERE dictionary_id = ?", dictionaryId);
    }

    @Override
    public int deleteByWordId(Long wordId) {
        return jdbc.update("DELETE FROM translations WHERE source_word_id = ? OR target_word_id = ?", wordId, wordId);
    }
}
