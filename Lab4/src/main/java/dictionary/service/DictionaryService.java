package dictionary.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Dictionary;
import dictionary.repository.DictionaryRepository;
import dictionary.repository.TranslationRepository;
import dictionary.util.Validation;


@Service
public class DictionaryService {

    private final DictionaryRepository dictionaryRepository;
    private final LanguageService languageService;
    private final TranslationRepository translationRepository;


    @Autowired
    public DictionaryService(DictionaryRepository dictionaryRepository,
                             LanguageService languageService,
                             TranslationRepository translationRepository) {
        this.dictionaryRepository = dictionaryRepository;
        this.languageService = languageService;
        this.translationRepository = translationRepository;
    }

    public List<Dictionary> findAll() {
        return dictionaryRepository.findAll();
    }

    /** Посилання з тіла запиту: відсутній об'єкт означає некоректні дані, а не 404. */
    public Dictionary requireReference(Long id) {
        return dictionaryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Пов'язаний об'єкт Dictionary з id=" + id + " не існує"));
    }

    public Dictionary getById(Long id) {
        return dictionaryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Словник з id=" + id + " не знайдено"));
    }

    public Optional<Dictionary> findByLanguages(Long sourceLanguageId, Long targetLanguageId) {
        return dictionaryRepository.findBySourceLanguageIdAndTargetLanguageId(sourceLanguageId, targetLanguageId);
    }

    public Dictionary create(String name, Long sourceLanguageId, Long targetLanguageId) {
        String trimmedName = Validation.requireText(name, "Назва");
        validateLanguages(sourceLanguageId, targetLanguageId, null);
        return dictionaryRepository.save(new Dictionary(trimmedName, sourceLanguageId, targetLanguageId));
    }

    public Dictionary update(Long id, String name, Long sourceLanguageId, Long targetLanguageId) {
        Dictionary dictionary = getById(id);
        String trimmedName = Validation.requireText(name, "Назва");
        validateLanguages(sourceLanguageId, targetLanguageId, id);

        boolean languagesChanged = !dictionary.getSourceLanguageId().equals(sourceLanguageId)
                || !dictionary.getTargetLanguageId().equals(targetLanguageId);
        if (languagesChanged && translationRepository.existsByDictionaryId(id)) {
            throw new ConflictException("Не можна змінити мови словника, у якому вже є переклади");
        }

        dictionary.setName(trimmedName);
        dictionary.setSourceLanguageId(sourceLanguageId);
        dictionary.setTargetLanguageId(targetLanguageId);
        return dictionaryRepository.save(dictionary);
    }


    public void delete(Long id) {
        getById(id);
        translationRepository.deleteByDictionaryId(id);
        dictionaryRepository.deleteById(id);
    }

    private void validateLanguages(Long sourceId, Long targetId, Long selfId) {
        Validation.requireId(sourceId, "Мова джерела");
        Validation.requireId(targetId, "Мова перекладу");
        if (sourceId.equals(targetId)) {
            throw new BusinessException("Мова джерела та мова перекладу мають бути різними");
        }
        languageService.requireReference(sourceId);
        languageService.requireReference(targetId);
        dictionaryRepository.findBySourceLanguageIdAndTargetLanguageId(sourceId, targetId)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Словник для цієї пари мов уже існує: «" + existing.getName() + "»");
                });
    }
}
