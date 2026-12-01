package dictionary.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dictionary.exception.BusinessException;
import dictionary.model.Dictionary;
import dictionary.model.Translation;
import dictionary.model.Word;
import dictionary.util.Validation;

@Service
public class DictionaryImportServiceImpl implements DictionaryImportService {

    private final DictionaryService dictionaryService;
    private final WordService wordService;
    private final TranslationService translationService;

    public DictionaryImportServiceImpl(DictionaryService dictionaryService,
                                       WordService wordService,
                                       TranslationService translationService) {
        this.dictionaryService = dictionaryService;
        this.wordService = wordService;
        this.translationService = translationService;
    }

    /*
     * Одна транзакція на весь пакет: методи інших сервісів приєднуються до неї
     * (propagation = REQUIRED). BusinessException є RuntimeException, тому Spring
     * відкочує всі вставки, зокрема зроблені до помилки.
     */
    @Override
    @Transactional
    public ImportResult importEntries(Long dictionaryId, List<Entry> entries) {
        Dictionary dictionary = dictionaryService.getById(dictionaryId);
        if (entries == null || entries.isEmpty()) {
            throw new BusinessException("Список статей порожній");
        }

        int wordsCreated = 0;
        List<Translation> translations = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry == null || entry.targets() == null || entry.targets().isEmpty()) {
                throw new BusinessException("Кожна стаття повинна мати слово та хоча б один переклад");
            }
            Resolved source = findOrCreate(entry.source(), dictionary.getSourceLanguageId());
            wordsCreated += source.created();
            for (String text : entry.targets()) {
                Resolved target = findOrCreate(text, dictionary.getTargetLanguageId());
                wordsCreated += target.created();
                translations.add(translationService.create(
                        dictionaryId, source.word().getId(), target.word().getId()));
            }
        }
        return new ImportResult(dictionaryId, wordsCreated, translations);
    }

    private record Resolved(Word word, int created) {
    }

    private Resolved findOrCreate(String text, Long languageId) {
        Validation.requireText(text, "Слово");
        return wordService.findInLanguage(languageId, text)
                .map(word -> new Resolved(word, 0))
                .orElseGet(() -> new Resolved(wordService.create(text, languageId), 1));
    }
}
