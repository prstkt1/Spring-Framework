package dictionary.repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Dictionary;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-template")
public class JdbcTemplateDictionaryDao implements DictionaryDao {

    private final JdbcTemplate jdbc;

    public JdbcTemplateDictionaryDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Dictionary dictionary) {
        String sql = "INSERT INTO dictionaries (name, source_language_id, target_language_id) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, dictionary.getName());
            ps.setLong(2, dictionary.getSourceLanguageId());
            ps.setLong(3, dictionary.getTargetLanguageId());
            return ps;
        }, keyHolder);
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Dictionary> read(Long id) {
        return jdbc.query("SELECT id, name, source_language_id, target_language_id FROM dictionaries WHERE id = ?", RowMappers.DICTIONARY, id).stream().findFirst();
    }

    @Override
    public List<Dictionary> findAll() {
        return jdbc.query("SELECT id, name, source_language_id, target_language_id FROM dictionaries ORDER BY id", RowMappers.DICTIONARY);
    }

    @Override
    public boolean update(Dictionary dictionary) {
        return jdbc.update("UPDATE dictionaries SET name = ?, source_language_id = ?, target_language_id = ? WHERE id = ?",
                dictionary.getName(), dictionary.getSourceLanguageId(), dictionary.getTargetLanguageId(), dictionary.getId()) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.update("DELETE FROM dictionaries WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Dictionary> findByLanguages(Long sourceLanguageId, Long targetLanguageId) {
        return jdbc.query("SELECT id, name, source_language_id, target_language_id FROM dictionaries WHERE source_language_id = ? AND target_language_id = ?",
                RowMappers.DICTIONARY, sourceLanguageId, targetLanguageId).stream().findFirst();
    }

    @Override
    public boolean existsByLanguageId(Long languageId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM dictionaries WHERE source_language_id = ? OR target_language_id = ?)",
                Boolean.class, languageId, languageId));
    }
}
