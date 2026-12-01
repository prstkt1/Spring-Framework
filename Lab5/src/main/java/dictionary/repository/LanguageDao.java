package dictionary.repository;


import java.util.Optional;

import dictionary.model.Language;

public interface LanguageDao extends CrudDao<Language> {

    Optional<Language> findByCode(String code);
}
