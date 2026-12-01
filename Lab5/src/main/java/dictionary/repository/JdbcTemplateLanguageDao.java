package dictionary.repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import dictionary.model.Language;

@Repository
@ConditionalOnProperty(name = "dictionary.dao", havingValue = "jdbc-template")
public class JdbcTemplateLanguageDao implements LanguageDao {

    private final JdbcTemplate jdbc;

    public JdbcTemplateLanguageDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long create(Language language) {
        String sql = "INSERT INTO languages (code, name) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, language.getCode());
            ps.setString(2, language.getName());
            return ps;
        }, keyHolder);
        return keyHolder.getKeyAs(Long.class);
    }

    @Override
    public Optional<Language> read(Long id) {
        return jdbc.query("SELECT id, code, name FROM languages WHERE id = ?", RowMappers.LANGUAGE, id).stream().findFirst();
    }

    @Override
    public List<Language> findAll() {
        return jdbc.query("SELECT id, code, name FROM languages ORDER BY id", RowMappers.LANGUAGE);
    }

    @Override
    public boolean update(Language language) {
        return jdbc.update("UPDATE languages SET code = ?, name = ? WHERE id = ?",
                language.getCode(), language.getName(), language.getId()) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return jdbc.update("DELETE FROM languages WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<Language> findByCode(String code) {
        return jdbc.query("SELECT id, code, name FROM languages WHERE LOWER(code) = LOWER(?)",
                RowMappers.LANGUAGE, code).stream().findFirst();
    }
}
