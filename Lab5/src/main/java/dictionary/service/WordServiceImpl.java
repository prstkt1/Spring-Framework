package dictionary.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dictionary.component.WordNormalizer;
import dictionary.exception.BusinessException;
import dictionary.exception.ConflictException;
import dictionary.exception.NotFoundException;
import dictionary.model.Word;
import dictionary.repository.TranslationDao;
import dictionary.repository.WordDao;
import dictionary.repository.WordSort;
import dictionary.util.Validation;


@Service
public class WordServiceImpl implements WordService {

    private final WordDao wordDao;
    private final LanguageService languageService;
    private final TranslationDao translationDao;

    private WordNormalizer normalizer;


    @Autowired
    public WordServiceImpl(WordDao wordDao,
                       LanguageService languageService,
                       TranslationDao translationDao) {
        this.wordDao = wordDao;
        this.languageService = languageService;
        this.translationDao = translationDao;
    }


    @Autowired
    public void setNormalizer(WordNormalizer normalizer) {
        this.normalizer = normalizer;
    }

    @Override
    public List<Word> findAll() {
        return wordDao.findAll();
    }

    @Override
    public List<Word> findByLanguage(Long languageId) {
        return wordDao.findByLanguageId(languageId);
    }

    /** Підрахунок і вибірка виконуються в одній транзакції лише для читання. */
    @Override
    @Transactional(readOnly = true)
    public WordPage search(Long languageId, String textPart, WordSort sort, int page, int size) {
        String needle = textPart == null ? "" : textPart.trim().toLowerCase(Locale.ROOT);
        List<Word> content = wordDao.search(languageId, needle, sort, size, (long) page * size);
        return new WordPage(content, wordDao.count(languageId, needle));
    }

    /** Посилання з тіла запиту: відсутній об'єкт означає некоректні дані, а не 404. */
    @Override
    public Word requireReference(Long id) {
        return wordDao.read(id)
                .orElseThrow(() -> new BusinessException("Пов'язаний об'єкт Word з id=" + id + " не існує"));
    }

    @Override
    public Word getById(Long id) {
        return wordDao.read(id)
                .orElseThrow(() -> new NotFoundException("Слово з id=" + id + " не знайдено"));
    }


    @Override
    public Optional<Word> findInLanguage(Long languageId, String text) {
        return wordDao.findByLanguageIdAndText(languageId, normalizer.normalize(text));
    }

    @Override
    @Transactional
    public Word create(String text, Long languageId) {
        String normalizedText = requireWord(text);
        Validation.requireId(languageId, "Мова");
        languageService.requireReference(languageId);
        ensureUnique(languageId, normalizedText, null);
        Word word = new Word(normalizedText, languageId);
        word.setId(wordDao.create(word));
        return word;
    }

    @Override
    @Transactional
    public Word update(Long id, String text, Long languageId) {
        Word word = getById(id);
        String normalizedText = requireWord(text);
        Validation.requireId(languageId, "Мова");
        languageService.requireReference(languageId);
        ensureUnique(languageId, normalizedText, id);

        if (!word.getLanguageId().equals(languageId) && translationDao.existsByWordId(id)) {
            throw new ConflictException("Не можна змінити мову слова, яке вже використовується в перекладах");
        }

        word.setText(normalizedText);
        word.setLanguageId(languageId);
        wordDao.update(word);
        return word;
    }


    @Override
    @Transactional
    public void delete(Long id) {
        getById(id);
        translationDao.deleteByWordId(id);
        wordDao.delete(id);
    }

    private String requireWord(String text) {
        Validation.requireText(text, "Слово");
        return Validation.requireText(normalizer.normalize(text), "Слово", 100);
    }

    private void ensureUnique(Long languageId, String text, Long selfId) {
        wordDao.findByLanguageIdAndText(languageId, text)
                .filter(existing -> !existing.getId().equals(selfId))
                .ifPresent(existing -> {
                    throw new ConflictException("Слово «" + text + "» уже є в цій мові");
                });
    }
}
