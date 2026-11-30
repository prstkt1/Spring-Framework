package dictionary.service;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Language;
import dictionary.repository.DictionaryRepository;
import dictionary.repository.LanguageRepository;
import dictionary.repository.WordRepository;
import dictionary.util.Validation;


@Service
public class LanguageService {

    private final LanguageRepository languageRepository;
    private final DictionaryRepository dictionaryRepository;
    private final WordRepository wordRepository;


    @Autowired
    public LanguageService(LanguageRepository languageRepository,
                           DictionaryRepository dictionaryRepository,
                           WordRepository wordRepository) {
        this.languageRepository = languageRepository;
        this.dictionaryRepository = dictionaryRepository;
        this.wordRepository = wordRepository;
    }

    public List<Language> findAll() {
        return languageRepository.findAll();
    }

    /** Посилання з тіла запиту: відсутній об'єкт означає некоректні дані, а не 404. */
    public Language requireReference(Long id) {
        return languageRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Пов'язаний об'єкт Language з id=" + id + " не існує"));
    }

    public Language getById(Long id) {
        return languageRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Мову з id=" + id + " не знайдено"));
    }

    public Language create(String code, String name) {
        String normalizedCode = normalizeCode(code);
        String trimmedName = Validation.requireText(name, "Назва");
        ensureCodeIsUnique(normalizedCode, null);
        return languageRepository.save(new Language(normalizedCode, trimmedName));
    }

    public Language update(Long id, String code, String name) {
        Language language = getById(id);
        String normalizedCode = normalizeCode(code);
        String trimmedName = Validation.requireText(name, "Назва");
        ensureCodeIsUnique(normalizedCode, id);
        language.setCode(normalizedCode);
        language.setName(trimmedName);
        return languageRepository.save(language);
    }

    public void delete(Long id) {
        Language language = getById(id);
        if (dictionaryRepository.existsByLanguageId(id)) {
            throw new ConflictException("Не можна видалити мову «" + language.getName() + "»: вона використовується у словниках");
        }
        if (wordRepository.existsByLanguageId(id)) {
            throw new ConflictException("Не можна видалити мову «" + language.getName() + "»: для неї є слова");
        }
        languageRepository.deleteById(id);
    }

    private String normalizeCode(String code) {
        return Validation.requireText(code, "Код мови").toLowerCase(Locale.ROOT);
    }

    private void ensureCodeIsUnique(String code, Long selfId) {
        languageRepository.findByCode(code)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Мова з кодом «" + code + "» уже існує");
                });
    }
}
