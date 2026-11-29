package dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dictionary.exception.BusinessException;
import dictionary.model.Dictionary;
import dictionary.model.Language;
import dictionary.model.Word;
import dictionary.service.DictionaryService;
import dictionary.service.LanguageService;
import dictionary.service.TranslationResult;
import dictionary.service.TranslationService;
import dictionary.service.TranslatorService;
import dictionary.service.WordService;

@SpringBootTest
class ServicesTest {

    @Autowired
    private LanguageService languageService;
    @Autowired
    private DictionaryService dictionaryService;
    @Autowired
    private WordService wordService;
    @Autowired
    private TranslationService translationService;
    @Autowired
    private TranslatorService translatorService;

    private Language language(String code) {
        return languageService.findAll().stream().filter(l -> l.getCode().equals(code)).findFirst().orElseThrow();
    }

    private Dictionary dictionary(String name) {
        return dictionaryService.findAll().stream().filter(d -> d.getName().equals(name)).findFirst().orElseThrow();
    }

    // ---- сценарій користувача ----

    @Test
    void translatesByDictionary() {
        Dictionary ukEn = dictionary("Українсько-англійський");
        TranslationResult result = translatorService.translate("  Привіт ", ukEn.getId());
        assertEquals(List.of("hello", "hi"), result.getTranslations());
        assertTrue(result.isFound());
    }

    @Test
    void translatesByLanguagePair() {
        TranslationResult result = translatorService.translate("book", language("en").getId(), language("de").getId());
        assertEquals(List.of("buch"), result.getTranslations());
    }

    @Test
    void unknownWordGivesEmptyResult() {
        TranslationResult result = translatorService.translate("абракадабра", dictionary("Українсько-англійський").getId());
        assertFalse(result.isFound());
    }

    @Test
    void missingLanguagePairIsRejected() {
        assertThrows(BusinessException.class,
                () -> translatorService.translate("hallo", language("de").getId(), language("uk").getId()));
    }

    @Test
    void everyTranslationIsLoggedInHistory() {
        translatorService.translate("дім", dictionary("Українсько-англійський").getId());
        assertEquals("дім", translatorService.getHistory().get(0).getQuery());
    }

    // ---- сценарії адміністратора ----

    @Test
    void languageCodeMustBeUnique() {
        assertThrows(BusinessException.class, () -> languageService.create("UK", "Дублікат"));
    }

    @Test
    void languageInUseCannotBeDeleted() {
        assertThrows(BusinessException.class, () -> languageService.delete(language("uk").getId()));
    }

    @Test
    void languageCrud() {
        Language fr = languageService.create("fr", "Французька");
        languageService.update(fr.getId(), "fr", "Французька мова");
        assertEquals("Французька мова", languageService.getById(fr.getId()).getName());
        languageService.delete(fr.getId());
        assertThrows(BusinessException.class, () -> languageService.getById(fr.getId()));
    }

    @Test
    void translationLanguagesMustMatchDictionary() {
        Dictionary ukEn = dictionary("Українсько-англійський");
        Word german = wordService.findInLanguage(language("de").getId(), "haus").orElseThrow();
        Word ukrainian = wordService.findInLanguage(language("uk").getId(), "дім").orElseThrow();
        assertThrows(BusinessException.class,
                () -> translationService.create(ukEn.getId(), ukrainian.getId(), german.getId()));
    }

    @Test
    void deletingWordRemovesItsTranslations() {
        Language it = languageService.create("it", "Італійська");
        Language en = language("en");
        Dictionary dict = dictionaryService.create("Італійсько-англійський", it.getId(), en.getId());
        Word ciao = wordService.create("Ciao", it.getId());
        Word hello = wordService.findInLanguage(en.getId(), "hello").orElseThrow();
        translationService.create(dict.getId(), ciao.getId(), hello.getId());
        assertEquals(1, translationService.findTargetWords(dict.getId(), ciao.getId()).size());

        wordService.delete(ciao.getId());
        assertTrue(translationService.findTargetWords(dict.getId(), ciao.getId()).isEmpty());

        dictionaryService.delete(dict.getId());
        languageService.delete(it.getId());
    }

    @Test
    void dictionaryNeedsDifferentLanguages() {
        Language uk = language("uk");
        assertThrows(BusinessException.class, () -> dictionaryService.create("Некоректний", uk.getId(), uk.getId()));
    }
}
