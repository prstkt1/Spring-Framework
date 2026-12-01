package dictionary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Word;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-client", matchIfMissing = true)
public class JdbcClientWordDao implements WordDao {

    private final JdbcClient jdbc;

    public JdbcClientWordDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Word word) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO words (text, language_id) VALUES (:text, :language_id)")
                .param("text", word.getText())
                .param("language_id", word.getLanguageId())
                .update(keyHolder, "id");
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Word> read(Long id) {
        return jdbc.sql("SELECT id, text, language_id FROM words WHERE id = :id")
                .param("id", id)
                .query(RowMappers.WORD)
                .optional();
    }

    @Override
    public List<Word> findAll() {
        return jdbc.sql("SELECT id, text, language_id FROM words ORDER BY id")
                .query(RowMappers.WORD)
                .list();
    }

    @Override
    public boolean update(Word word) {
        return jdbc.sql("UPDATE words SET text = :text, language_id = :language_id WHERE id = :id")
                .param("text", word.getText())
                .param("language_id", word.getLanguageId())
                .param("id", word.getId())
                .update() > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.sql("DELETE FROM words WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }

    @Override
    public List<Word> findByLanguageId(Long languageId) {
        return jdbc.sql("SELECT id, text, language_id FROM words WHERE language_id = :languageId ORDER BY id")
                .param("languageId", languageId)
                .query(RowMappers.WORD)
                .list();
    }

    @Override
    public Optional<Word> findByLanguageIdAndText(Long languageId, String text) {
        return jdbc.sql("SELECT id, text, language_id FROM words WHERE language_id = :languageId AND text = :text")
                .param("languageId", languageId)
                .param("text", text)
                .query(RowMappers.WORD)
                .optional();
    }

    @Override
    public boolean existsByLanguageId(Long languageId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM words WHERE language_id = :languageId)")
                .param("languageId", languageId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public List<Word> search(Long languageId, String textPart, WordSort sort, int limit, long offset) {
        WordFilter filter = WordFilter.of(languageId, textPart);
        return jdbc.sql("SELECT id, text, language_id FROM words" + filter.where()
                        + " ORDER BY " + sort.orderBy() + " LIMIT ? OFFSET ?")
                .params(filter.args())
                .param(limit)
                .param(offset)
                .query(RowMappers.WORD)
                .list();
    }

    @Override
    public long count(Long languageId, String textPart) {
        WordFilter filter = WordFilter.of(languageId, textPart);
        return jdbc.sql("SELECT COUNT(*) FROM words" + filter.where())
                .params(filter.args())
                .query(Long.class)
                .single();
    }
}
