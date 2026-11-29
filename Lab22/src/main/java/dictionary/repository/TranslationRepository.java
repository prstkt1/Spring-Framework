package dictionary.repository;

import java.util.List;
import java.util.Optional;

import dictionary.model.Translation;

public interface TranslationRepository extends BaseRepository<Translation> {

    List<Translation> findByDictionaryIdAndSourceWordId(Long dictionaryId, Long sourceWordId);

    Optional<Translation> findByDictionaryIdAndSourceWordIdAndTargetWordId(
            Long dictionaryId, Long sourceWordId, Long targetWordId);

    boolean existsByDictionaryId(Long dictionaryId);


    boolean existsByWordId(Long wordId);

    void deleteByDictionaryId(Long dictionaryId);

    void deleteByWordId(Long wordId);
}
