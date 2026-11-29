package dictionary.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dictionary.exception.BusinessException;
import dictionary.service.DictionaryService;
import dictionary.service.LanguageService;
import dictionary.service.TranslationResult;
import dictionary.service.TranslatorService;


@Controller
@RequestMapping("/translate")
public class TranslateController {

    private final TranslatorService translatorService;
    private final DictionaryService dictionaryService;
    private final LanguageService languageService;

    public TranslateController(TranslatorService translatorService,
                               DictionaryService dictionaryService,
                               LanguageService languageService) {
        this.translatorService = translatorService;
        this.dictionaryService = dictionaryService;
        this.languageService = languageService;
    }


    @GetMapping
    public String translate(@RequestParam(required = false) Long dictionaryId,
                            @RequestParam(required = false) Long fromId,
                            @RequestParam(required = false) Long toId,
                            @RequestParam(required = false) String word,
                            Model model) {
        if (word != null) {
            try {
                TranslationResult result = dictionaryId != null
                        ? translatorService.translate(word, dictionaryId)
                        : translatorService.translate(word, fromId, toId);
                model.addAttribute("result", result);
            } catch (BusinessException e) {
                model.addAttribute("error", e.getMessage());
            }
        }

        model.addAttribute("dictionaries", dictionaryService.findAll());
        model.addAttribute("languages", languageService.findAll());
        model.addAttribute("history", translatorService.getHistory());
        model.addAttribute("dictionaryId", dictionaryId);
        model.addAttribute("fromId", fromId);
        model.addAttribute("toId", toId);
        model.addAttribute("word", word);
        return "translate";
    }
}
