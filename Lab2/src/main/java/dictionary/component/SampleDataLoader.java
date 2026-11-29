package dictionary.component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import dictionary.model.Dictionary;
import dictionary.model.Language;
import dictionary.model.Word;
import dictionary.service.DictionaryService;
import dictionary.service.LanguageService;
import dictionary.service.TranslationService;
import dictionary.service.WordService;

@Component
public class SampleDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataLoader.class);

    private final LanguageService languageService;
    private final DictionaryService dictionaryService;
    private final WordService wordService;
    private final TranslationService translationService;

    public SampleDataLoader(LanguageService languageService,
                            DictionaryService dictionaryService,
                            WordService wordService,
                            TranslationService translationService) {
        this.languageService = languageService;
        this.dictionaryService = dictionaryService;
        this.wordService = wordService;
        this.translationService = translationService;
    }

    @Override
    public void run(ApplicationArguments args) {
        Language uk = languageService.create("uk", "Українська");
        Language en = languageService.create("en", "Англійська");
        Language de = languageService.create("de", "Німецька");

        Dictionary ukEn = dictionaryService.create("Українсько-англійський", uk.getId(), en.getId());
        Dictionary enUk = dictionaryService.create("Англо-український", en.getId(), uk.getId());
        Dictionary enDe = dictionaryService.create("Англо-німецький", en.getId(), de.getId());

        Word pryvit = wordService.create("привіт", uk.getId());
        Word knyha = wordService.create("книга", uk.getId());
        Word dim = wordService.create("дім", uk.getId());
        Word diakuiu = wordService.create("дякую", uk.getId());

        Word hello = wordService.create("hello", en.getId());
        Word hi = wordService.create("hi", en.getId());
        Word book = wordService.create("book", en.getId());
        Word house = wordService.create("house", en.getId());
        Word home = wordService.create("home", en.getId());
        Word thankYou = wordService.create("thank you", en.getId());

        Word hallo = wordService.create("hallo", de.getId());
        Word buch = wordService.create("buch", de.getId());
        Word haus = wordService.create("haus", de.getId());
        Word danke = wordService.create("danke", de.getId());


        link(ukEn, pryvit, hello);
        link(ukEn, pryvit, hi);
        link(ukEn, knyha, book);
        link(ukEn, dim, house);
        link(ukEn, dim, home);
        link(ukEn, diakuiu, thankYou);


        link(enUk, hello, pryvit);
        link(enUk, hi, pryvit);
        link(enUk, book, knyha);
        link(enUk, house, dim);
        link(enUk, home, dim);
        link(enUk, thankYou, diakuiu);


        link(enDe, hello, hallo);
        link(enDe, book, buch);
        link(enDe, house, haus);
        link(enDe, home, haus);
        link(enDe, thankYou, danke);

        log.info("Завантажено початкові дані: {} мов, {} словників, {} слів, {} перекладів",
                languageService.findAll().size(), dictionaryService.findAll().size(),
                wordService.findAll().size(), translationService.findAll().size());
    }

    private void link(Dictionary dictionary, Word source, Word target) {
        translationService.create(dictionary.getId(), source.getId(), target.getId());
    }
}
