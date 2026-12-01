package dictionary.service;

import java.util.List;
import java.util.Optional;

import dictionary.model.Word;
import dictionary.repository.WordSort;

public interface WordService {

    List<Word> findAll();

    List<Word> findByLanguage(Long languageId);

    WordPage search(Long languageId, String textPart, WordSort sort, int page, int size);

    Word requireReference(Long id);

    Word getById(Long id);

    Optional<Word> findInLanguage(Long languageId, String text);

    Word create(String text, Long languageId);

    Word update(Long id, String text, Long languageId);

    void delete(Long id);
}
