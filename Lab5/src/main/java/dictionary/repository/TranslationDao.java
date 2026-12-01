package dictionary.repository;


import java.util.List;
import java.util.Optional;

import dictionary.model.Translation;

public interface TranslationDao extends CrudDao<Translation> {

    List<Translation> findByDictionaryIdAndSourceWordId(Long dictionaryId, Long sourceWordId);

    Optional<Translation> findExact(Long dictionaryId, Long sourceWordId, Long targetWordId);

    boolean existsByDictionaryId(Long dictionaryId);

    boolean existsByWordId(Long wordId);

    int deleteByDictionaryId(Long dictionaryId);

    int deleteByWordId(Long wordId);
}
