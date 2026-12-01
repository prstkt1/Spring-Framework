package dictionary.service;

import java.util.List;
import java.util.Optional;

import dictionary.model.Dictionary;

public interface DictionaryService {

    List<Dictionary> findAll();

    Dictionary requireReference(Long id);

    Dictionary getById(Long id);

    Optional<Dictionary> findByLanguages(Long sourceLanguageId, Long targetLanguageId);

    Dictionary create(String name, Long sourceLanguageId, Long targetLanguageId);

    Dictionary update(Long id, String name, Long sourceLanguageId, Long targetLanguageId);

    void delete(Long id);
}
