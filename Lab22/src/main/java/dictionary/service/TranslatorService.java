package dictionary.service;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dictionary.exception.BusinessException;
import dictionary.model.Dictionary;
import dictionary.model.Word;
import dictionary.util.Validation;


@Service
public class TranslatorService {


    private final DictionaryService dictionaryService;
    private final WordService wordService;
    private final TranslationService translationService;


    private TranslationHistory history;


    @Autowired
    private ObjectProvider<TranslationSession> sessionProvider;

    @Autowired
    public TranslatorService(DictionaryService dictionaryService,
                             WordService wordService,
                             TranslationService translationService) {
        this.dictionaryService = dictionaryService;
        this.wordService = wordService;
        this.translationService = translationService;
    }

    @Autowired
    public void setHistory(TranslationHistory history) {
        this.history = history;
    }


    public TranslationResult translate(String text, Long dictionaryId) {
        Validation.requireId(dictionaryId, "Словник");
        String query = Validation.requireText(text, "Слово");
        Dictionary dictionary = dictionaryService.getById(dictionaryId);

        List<String> translations = wordService.findInLanguage(dictionary.getSourceLanguageId(), query)
                .map(word -> translationService.findTargetWords(dictionary.getId(), word.getId()).stream()
                        .map(Word::getText)
                        .toList())
                .orElse(List.of());

        TranslationSession session = sessionProvider.getObject();
        session.complete(query, dictionary.getName(), translations);
        history.add(session);

        return new TranslationResult(query, dictionary, translations);
    }


    public TranslationResult translate(String text, Long sourceLanguageId, Long targetLanguageId) {
        Validation.requireId(sourceLanguageId, "Мова джерела");
        Validation.requireId(targetLanguageId, "Мова перекладу");
        Dictionary dictionary = dictionaryService.findByLanguages(sourceLanguageId, targetLanguageId)
                .orElseThrow(() -> new BusinessException("Словника для обраної пари мов не існує"));
        return translate(text, dictionary.getId());
    }

    public List<TranslationSession> getHistory() {
        return history.getEntries();
    }
}
