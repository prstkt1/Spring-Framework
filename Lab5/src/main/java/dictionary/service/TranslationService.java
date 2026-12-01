package dictionary.service;

import java.util.List;

import dictionary.model.Translation;
import dictionary.model.Word;

public interface TranslationService {

    List<Translation> findAll();

    Translation getById(Long id);

    List<Word> findTargetWords(Long dictionaryId, Long sourceWordId);

    Translation create(Long dictionaryId, Long sourceWordId, Long targetWordId);

    Translation update(Long id, Long dictionaryId, Long sourceWordId, Long targetWordId);

    void delete(Long id);
}
