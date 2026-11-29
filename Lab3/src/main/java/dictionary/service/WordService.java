package dictionary.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dictionary.component.WordNormalizer;
import dictionary.exception.BusinessException;
import dictionary.model.Word;
import dictionary.repository.TranslationRepository;
import dictionary.repository.WordRepository;
import dictionary.util.Validation;


@Service
public class WordService {

    private final WordRepository wordRepository;
    private final LanguageService languageService;
    private final TranslationRepository translationRepository;

    private WordNormalizer normalizer;


    @Autowired
    public WordService(WordRepository wordRepository,
                       LanguageService languageService,
                       TranslationRepository translationRepository) {
        this.wordRepository = wordRepository;
        this.languageService = languageService;
        this.translationRepository = translationRepository;
    }


    @Autowired
    public void setNormalizer(WordNormalizer normalizer) {
        this.normalizer = normalizer;
    }

    public List<Word> findAll() {
        return wordRepository.findAll();
    }

    public List<Word> findByLanguage(Long languageId) {
        return wordRepository.findByLanguageId(languageId);
    }

    public Word getById(Long id) {
        return wordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Слово з id=" + id + " не знайдено"));
    }


    public Optional<Word> findInLanguage(Long languageId, String text) {
        return wordRepository.findByLanguageIdAndText(languageId, normalizer.normalize(text));
    }

    public Word create(String text, Long languageId) {
        String normalizedText = requireWord(text);
        Validation.requireId(languageId, "Мова");
        languageService.getById(languageId);
        ensureUnique(languageId, normalizedText, null);
        return wordRepository.save(new Word(normalizedText, languageId));
    }

    public Word update(Long id, String text, Long languageId) {
        Word word = getById(id);
        String normalizedText = requireWord(text);
        Validation.requireId(languageId, "Мова");
        languageService.getById(languageId);
        ensureUnique(languageId, normalizedText, id);

        if (!word.getLanguageId().equals(languageId) && translationRepository.existsByWordId(id)) {
            throw new BusinessException("Не можна змінити мову слова, яке вже використовується в перекладах");
        }

        word.setText(normalizedText);
        word.setLanguageId(languageId);
        return wordRepository.save(word);
    }


    public void delete(Long id) {
        getById(id);
        translationRepository.deleteByWordId(id);
        wordRepository.deleteById(id);
    }

    private String requireWord(String text) {
        Validation.requireText(text, "Слово");
        return normalizer.normalize(text);
    }

    private void ensureUnique(Long languageId, String text, Long selfId) {
        wordRepository.findByLanguageIdAndText(languageId, text)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new BusinessException("Слово «" + text + "» уже є в цій мові");
                });
    }
}
