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
import dictionary.util.Lookup;


@Controller
@RequestMapping("/admin/dictionaries")
public class AdminDictionaryController extends AdminControllerSupport {

    private static final String LIST_URL = "/admin/dictionaries";

    private final DictionaryService dictionaryService;
    private final LanguageService languageService;

    public AdminDictionaryController(DictionaryService dictionaryService, LanguageService languageService) {
        this.dictionaryService = dictionaryService;
        this.languageService = languageService;
    }

    @GetMapping
    public String list(Model model) {
        var languages = languageService.findAll();
        model.addAttribute("dictionaries", dictionaryService.findAll());
        model.addAttribute("languages", languages);
        model.addAttribute("languagesById", Lookup.byId(languages));
        return "admin/dictionaries";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("editing", dictionaryService.getById(id));
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:" + LIST_URL;
        }
        return list(model);
    }

    @PostMapping
    public String create(@RequestParam(required = false) String name,
                         @RequestParam(required = false) Long sourceLanguageId,
                         @RequestParam(required = false) Long targetLanguageId,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> "Словник «"
                + dictionaryService.create(name, sourceLanguageId, targetLanguageId).getName() + "» додано");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) String name,
                         @RequestParam(required = false) Long sourceLanguageId,
                         @RequestParam(required = false) Long targetLanguageId,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> "Словник «"
                + dictionaryService.update(id, name, sourceLanguageId, targetLanguageId).getName() + "» оновлено");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> {
            dictionaryService.delete(id);
            return "Словник разом з його перекладами видалено";
        });
    }
}
