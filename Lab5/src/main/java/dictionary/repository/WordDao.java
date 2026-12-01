package dictionary.repository;


import java.util.List;
import java.util.Optional;

import dictionary.model.Word;

public interface WordDao extends CrudDao<Word> {

    List<Word> findByLanguageId(Long languageId);

    Optional<Word> findByLanguageIdAndText(Long languageId, String text);

    boolean existsByLanguageId(Long languageId);

    /** Пошук з фільтрами та пагінацією; null-фільтр не враховується. */
    List<Word> search(Long languageId, String textPart, WordSort sort, int limit, long offset);

    long count(Long languageId, String textPart);
}
