package dictionary.service;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Language;
import dictionary.repository.DictionaryDao;
import dictionary.repository.LanguageDao;
import dictionary.repository.WordDao;
import dictionary.util.Validation;


@Service
public class LanguageServiceImpl implements LanguageService {

    private final LanguageDao languageDao;
    private final DictionaryDao dictionaryDao;
    private final WordDao wordDao;


    @Autowired
    public LanguageServiceImpl(LanguageDao languageDao,
                           DictionaryDao dictionaryDao,
                           WordDao wordDao) {
        this.languageDao = languageDao;
        this.dictionaryDao = dictionaryDao;
        this.wordDao = wordDao;
    }

    @Override
    public List<Language> findAll() {
        return languageDao.findAll();
    }

    /** Посилання з тіла запиту: відсутній об'єкт означає некоректні дані, а не 404. */
    @Override
    public Language requireReference(Long id) {
        return languageDao.read(id)
                .orElseThrow(() -> new BusinessException("Пов'язаний об'єкт Language з id=" + id + " не існує"));
    }

    @Override
    public Language getById(Long id) {
        return languageDao.read(id)
                .orElseThrow(() -> new NotFoundException("Мову з id=" + id + " не знайдено"));
    }

    @Override
    @Transactional
    public Language create(String code, String name) {
        String normalizedCode = normalizeCode(code);
        String trimmedName = Validation.requireText(name, "Назва", 100);
        ensureCodeIsUnique(normalizedCode, null);
        Language language = new Language(normalizedCode, trimmedName);
        language.setId(languageDao.create(language));
        return language;
    }

    @Override
    @Transactional
    public Language update(Long id, String code, String name) {
        Language language = getById(id);
        String normalizedCode = normalizeCode(code);
        String trimmedName = Validation.requireText(name, "Назва", 100);
        ensureCodeIsUnique(normalizedCode, id);
        language.setCode(normalizedCode);
        language.setName(trimmedName);
        languageDao.update(language);
        return language;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Language language = getById(id);
        if (dictionaryDao.existsByLanguageId(id)) {
            throw new ConflictException("Не можна видалити мову «" + language.getName() + "»: вона використовується у словниках");
        }
        if (wordDao.existsByLanguageId(id)) {
            throw new ConflictException("Не можна видалити мову «" + language.getName() + "»: для неї є слова");
        }
        languageDao.delete(id);
    }

    private String normalizeCode(String code) {
        return Validation.requireText(code, "Код мови", 10).toLowerCase(Locale.ROOT);
    }

    private void ensureCodeIsUnique(String code, Long selfId) {
        languageDao.findByCode(code)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Мова з кодом «" + code + "» уже існує");
                });
    }
}
