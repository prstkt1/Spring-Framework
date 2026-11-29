package dictionary.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dictionary.exception.BusinessException;
import dictionary.service.DictionaryService;
import dictionary.service.LanguageService;
import dictionary.service.TranslationService;
import dictionary.service.WordService;
import dictionary.util.Lookup;


@Controller
@RequestMapping("/admin/translations")
public class AdminTranslationController extends AdminControllerSupport {

    private static final String LIST_URL = "/admin/translations";

    private final TranslationService translationService;
    private final DictionaryService dictionaryService;
    private final WordService wordService;
    private final LanguageService languageService;

    public AdminTranslationController(TranslationService translationService,
                                      DictionaryService dictionaryService,
                                      WordService wordService,
                                      LanguageService languageService) {
        this.translationService = translationService;
        this.dictionaryService = dictionaryService;
        this.wordService = wordService;
        this.languageService = languageService;
    }

    @GetMapping
    public String list(Model model) {
        var dictionaries = dictionaryService.findAll();
        var words = wordService.findAll();
        model.addAttribute("translations", translationService.findAll());
        model.addAttribute("dictionaries", dictionaries);
        model.addAttribute("words", words);
        model.addAttribute("dictionariesById", Lookup.byId(dictionaries));
        model.addAttribute("wordsById", Lookup.byId(words));
        model.addAttribute("languagesById", Lookup.byId(languageService.findAll()));
        return "admin/translations";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("editing", translationService.getById(id));
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:" + LIST_URL;
        }
        return list(model);
    }

    @PostMapping
    public String create(@RequestParam(required = false) Long dictionaryId,
                         @RequestParam(required = false) Long sourceWordId,
                         @RequestParam(required = false) Long targetWordId,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> {
            translationService.create(dictionaryId, sourceWordId, targetWordId);
            return "Переклад додано";
        });
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) Long dictionaryId,
                         @RequestParam(required = false) Long sourceWordId,
                         @RequestParam(required = false) Long targetWordId,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> {
            translationService.update(id, dictionaryId, sourceWordId, targetWordId);
            return "Переклад оновлено";
        });
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> {
            translationService.delete(id);
            return "Переклад видалено";
        });
    }
}
