package dictionary.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Dictionary;
import dictionary.repository.DictionaryDao;
import dictionary.repository.TranslationDao;
import dictionary.util.Validation;


@Service
public class DictionaryServiceImpl implements DictionaryService {

    private final DictionaryDao dictionaryDao;
    private final LanguageService languageService;
    private final TranslationDao translationDao;


    @Autowired
    public DictionaryServiceImpl(DictionaryDao dictionaryDao,
                             LanguageService languageService,
                             TranslationDao translationDao) {
        this.dictionaryDao = dictionaryDao;
        this.languageService = languageService;
        this.translationDao = translationDao;
    }

    @Override
    public List<Dictionary> findAll() {
        return dictionaryDao.findAll();
    }

    /** Посилання з тіла запиту: відсутній об'єкт означає некоректні дані, а не 404. */
    @Override
    public Dictionary requireReference(Long id) {
        return dictionaryDao.read(id)
                .orElseThrow(() -> new BusinessException("Пов'язаний об'єкт Dictionary з id=" + id + " не існує"));
    }

    @Override
    public Dictionary getById(Long id) {
        return dictionaryDao.read(id)
                .orElseThrow(() -> new NotFoundException("Словник з id=" + id + " не знайдено"));
    }

    @Override
    public Optional<Dictionary> findByLanguages(Long sourceLanguageId, Long targetLanguageId) {
        return dictionaryDao.findByLanguages(sourceLanguageId, targetLanguageId);
    }

    @Override
    @Transactional
    public Dictionary create(String name, Long sourceLanguageId, Long targetLanguageId) {
        String trimmedName = Validation.requireText(name, "Назва", 100);
        validateLanguages(sourceLanguageId, targetLanguageId, null);
        Dictionary dictionary = new Dictionary(trimmedName, sourceLanguageId, targetLanguageId);
        dictionary.setId(dictionaryDao.create(dictionary));
        return dictionary;
    }

    @Override
    @Transactional
    public Dictionary update(Long id, String name, Long sourceLanguageId, Long targetLanguageId) {
        Dictionary dictionary = getById(id);
        String trimmedName = Validation.requireText(name, "Назва", 100);
        validateLanguages(sourceLanguageId, targetLanguageId, id);

        boolean languagesChanged = !dictionary.getSourceLanguageId().equals(sourceLanguageId)
                || !dictionary.getTargetLanguageId().equals(targetLanguageId);
        if (languagesChanged && translationDao.existsByDictionaryId(id)) {
            throw new ConflictException("Не можна змінити мови словника, у якому вже є переклади");
        }

        dictionary.setName(trimmedName);
        dictionary.setSourceLanguageId(sourceLanguageId);
        dictionary.setTargetLanguageId(targetLanguageId);
        dictionaryDao.update(dictionary);
        return dictionary;
    }


    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        translationDao.deleteByDictionaryId(id);
        dictionaryDao.delete(id);
    }

    private void validateLanguages(Long sourceId, Long targetId, Long selfId) {
        Validation.requireId(sourceId, "Мова джерела");
        Validation.requireId(targetId, "Мова перекладу");
        if (sourceId.equals(targetId)) {
            throw new BusinessException("Мова джерела та мова перекладу мають бути різними");
        }
        languageService.requireReference(sourceId);
        languageService.requireReference(targetId);
        dictionaryDao.findByLanguages(sourceId, targetId)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Словник для цієї пари мов уже існує: «" + existing.getName() + "»");
                });
    }
}
