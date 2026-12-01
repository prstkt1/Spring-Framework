package dictionary.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Dictionary;
import dictionary.model.Translation;
import dictionary.model.Word;
import dictionary.repository.TranslationDao;
import dictionary.util.Validation;


@Service
public class TranslationServiceImpl implements TranslationService {

    private final TranslationDao translationDao;
    private final DictionaryService dictionaryService;
    private final WordService wordService;

    @Autowired
    public TranslationServiceImpl(TranslationDao translationDao,
                              DictionaryService dictionaryService,
                              WordService wordService) {
        this.translationDao = translationDao;
        this.dictionaryService = dictionaryService;
        this.wordService = wordService;
    }

    @Override
    public List<Translation> findAll() {
        return translationDao.findAll();
    }

    @Override
    public Translation getById(Long id) {
        return translationDao.read(id)
                .orElseThrow(() -> new NotFoundException("Переклад з id=" + id + " не знайдено"));
    }


    @Override
    public List<Word> findTargetWords(Long dictionaryId, Long sourceWordId) {
        return translationDao.findByDictionaryIdAndSourceWordId(dictionaryId, sourceWordId).stream()
                .map(t -> wordService.getById(t.getTargetWordId()))
                .toList();
    }

    @Override
    @Transactional
    public Translation create(Long dictionaryId, Long sourceWordId, Long targetWordId) {
        validate(dictionaryId, sourceWordId, targetWordId, null);
        Translation translation = new Translation(dictionaryId, sourceWordId, targetWordId);
        translation.setId(translationDao.create(translation));
        return translation;
    }

    @Override
    @Transactional
    public Translation update(Long id, Long dictionaryId, Long sourceWordId, Long targetWordId) {
        Translation translation = getById(id);
        validate(dictionaryId, sourceWordId, targetWordId, id);
        translation.setDictionaryId(dictionaryId);
        translation.setSourceWordId(sourceWordId);
        translation.setTargetWordId(targetWordId);
        translationDao.update(translation);
        return translation;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        translationDao.delete(id);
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
        translationDao
                .findExact(dictionaryId, sourceWordId, targetWordId)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Такий переклад уже існує");
                });
    }
}
