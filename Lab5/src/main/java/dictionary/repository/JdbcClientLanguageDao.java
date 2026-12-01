package dictionary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Language;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-client", matchIfMissing = true)
public class JdbcClientLanguageDao implements LanguageDao {

    private final JdbcClient jdbc;

    public JdbcClientLanguageDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Language language) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO languages (code, name) VALUES (:code, :name)")
                .param("code", language.getCode())
                .param("name", language.getName())
                .update(keyHolder, "id");
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Language> read(Long id) {
        return jdbc.sql("SELECT id, code, name FROM languages WHERE id = :id")
                .param("id", id)
                .query(RowMappers.LANGUAGE)
                .optional();
    }

    @Override
    public List<Language> findAll() {
        return jdbc.sql("SELECT id, code, name FROM languages ORDER BY id")
                .query(RowMappers.LANGUAGE)
                .list();
    }

    @Override
    public boolean update(Language language) {
        return jdbc.sql("UPDATE languages SET code = :code, name = :name WHERE id = :id")
                .param("code", language.getCode())
                .param("name", language.getName())
                .param("id", language.getId())
                .update() > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.sql("DELETE FROM languages WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }

    @Override
    public Optional<Language> findByCode(String code) {
        return jdbc.sql("SELECT id, code, name FROM languages WHERE LOWER(code) = LOWER(:code)")
                .param("code", code)
                .query(RowMappers.LANGUAGE)
                .optional();
    }
}
