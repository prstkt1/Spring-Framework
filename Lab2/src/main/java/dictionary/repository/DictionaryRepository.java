package dictionary.repository;

import java.util.Optional;

import dictionary.model.Dictionary;

public interface DictionaryRepository extends BaseRepository<Dictionary> {

    Optional<Dictionary> findBySourceLanguageIdAndTargetLanguageId(Long sourceLanguageId, Long targetLanguageId);


    boolean existsByLanguageId(Long languageId);
}
