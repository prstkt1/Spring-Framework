package dictionary.repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Word;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-template")
public class JdbcTemplateWordDao implements WordDao {

    private final JdbcTemplate jdbc;

    public JdbcTemplateWordDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Word word) {
        String sql = "INSERT INTO words (text, language_id) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, word.getText());
            ps.setLong(2, word.getLanguageId());
            return ps;
        }, keyHolder);
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Word> read(Long id) {
        return jdbc.query("SELECT id, text, language_id FROM words WHERE id = ?", RowMappers.WORD, id).stream().findFirst();
    }

    @Override
    public List<Word> findAll() {
        return jdbc.query("SELECT id, text, language_id FROM words ORDER BY id", RowMappers.WORD);
    }

    @Override
    public boolean update(Word word) {
        return jdbc.update("UPDATE words SET text = ?, language_id = ? WHERE id = ?",
                word.getText(), word.getLanguageId(), word.getId()) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.update("DELETE FROM words WHERE id = ?", id) > 0;
    }

    @Override
    public List<Word> findByLanguageId(Long languageId) {
        return jdbc.query("SELECT id, text, language_id FROM words WHERE language_id = ? ORDER BY id",
                RowMappers.WORD, languageId);
    }

    @Override
    public Optional<Word> findByLanguageIdAndText(Long languageId, String text) {
        return jdbc.query("SELECT id, text, language_id FROM words WHERE language_id = ? AND text = ?",
                RowMappers.WORD, languageId, text).stream().findFirst();
    }

    @Override
    public boolean existsByLanguageId(Long languageId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM words WHERE language_id = ?)",
                Boolean.class, languageId));
    }

    @Override
    public List<Word> search(Long languageId, String textPart, WordSort sort, int limit, long offset) {
        WordFilter filter = WordFilter.of(languageId, textPart);
        List<Object> args = new ArrayList<>(filter.args());
        args.add(limit);
        args.add(offset);
        return jdbc.query("SELECT id, text, language_id FROM words" + filter.where()
                + " ORDER BY " + sort.orderBy() + " LIMIT ? OFFSET ?", RowMappers.WORD, args.toArray());
    }

    @Override
    public long count(Long languageId, String textPart) {
        WordFilter filter = WordFilter.of(languageId, textPart);
        return jdbc.queryForObject("SELECT COUNT(*) FROM words" + filter.where(), Long.class, filter.args().toArray());
    }
}
