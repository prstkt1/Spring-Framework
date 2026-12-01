package dictionary.repository;


import java.util.Optional;

import dictionary.model.Dictionary;

public interface DictionaryDao extends CrudDao<Dictionary> {

    Optional<Dictionary> findByLanguages(Long sourceLanguageId, Long targetLanguageId);

    boolean existsByLanguageId(Long languageId);
}
