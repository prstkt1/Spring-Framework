package dictionary.repository;

import java.util.List;
import java.util.Optional;

import dictionary.model.Word;

public interface WordRepository extends BaseRepository<Word> {

    List<Word> findByLanguageId(Long languageId);

    Optional<Word> findByLanguageIdAndText(Long languageId, String text);

    boolean existsByLanguageId(Long languageId);
}
