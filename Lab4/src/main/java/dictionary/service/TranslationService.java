package dictionary.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Dictionary;
import dictionary.model.Translation;
import dictionary.model.Word;
import dictionary.repository.TranslationRepository;
import dictionary.util.Validation;


@Service
public class TranslationService {

    private final TranslationRepository translationRepository;
    private final DictionaryService dictionaryService;
    private final WordService wordService;

    @Autowired
    public TranslationService(TranslationRepository translationRepository,
                              DictionaryService dictionaryService,
                              WordService wordService) {
        this.translationRepository = translationRepository;
        this.dictionaryService = dictionaryService;
        this.wordService = wordService;
    }

    public List<Translation> findAll() {
        return translationRepository.findAll();
    }

    public Translation getById(Long id) {
        return translationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Переклад з id=" + id + " не знайдено"));
    }


    public List<Word> findTargetWords(Long dictionaryId, Long sourceWordId) {
        return translationRepository.findByDictionaryIdAndSourceWordId(dictionaryId, sourceWordId).stream()
                .map(t -> wordService.getById(t.getTargetWordId()))
                .toList();
    }

    public Translation create(Long dictionaryId, Long sourceWordId, Long targetWordId) {
        validate(dictionaryId, sourceWordId, targetWordId, null);
        return translationRepository.save(new Translation(dictionaryId, sourceWordId, targetWordId));
    }

    public Translation update(Long id, Long dictionaryId, Long sourceWordId, Long targetWordId) {
        Translation translation = getById(id);
        validate(dictionaryId, sourceWordId, targetWordId, id);
        translation.setDictionaryId(dictionaryId);
        translation.setSourceWordId(sourceWordId);
        translation.setTargetWordId(targetWordId);
        return translationRepository.save(translation);
    }

    public void delete(Long id) {
        getById(id);
        translationRepository.deleteById(id);
    }


    private void validate(Long dictionaryId, Long sourceWordId, Long targetWordId, Long selfId) {
        Validation.requireId(dictionaryId, "Словник");
        Validation.requireId(sourceWordId, "Слово");
        Validation.requireId(targetWordId, "Переклад");

        Dictionary dictionary = dictionaryService.requireReference(dictionaryId);
        Word source = wordService.requireReference(sourceWordId);
        Word target = wordService.requireReference(targetWordId);

        if (!source.getLanguageId().equals(dictionary.getSourceLanguageId())) {
            throw new BusinessException("Слово «" + source.getText() + "» не належить мові джерела словника «"
                    + dictionary.getName() + "»");
        }
        if (!target.getLanguageId().equals(dictionary.getTargetLanguageId())) {
            throw new BusinessException("Слово «" + target.getText() + "» не належить мові перекладу словника «"
                    + dictionary.getName() + "»");
        }
        translationRepository
                .findByDictionaryIdAndSourceWordIdAndTargetWordId(dictionaryId, sourceWordId, targetWordId)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Такий переклад уже існує");
                });
    }
}
