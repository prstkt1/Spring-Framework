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
import dictionary.service.LanguageService;
import dictionary.service.WordService;
import dictionary.util.Lookup;


@Controller
@RequestMapping("/admin/words")
public class AdminWordController extends AdminControllerSupport {

    private static final String LIST_URL = "/admin/words";

    private final WordService wordService;
    private final LanguageService languageService;

    public AdminWordController(WordService wordService, LanguageService languageService) {
        this.wordService = wordService;
        this.languageService = languageService;
    }

    @GetMapping
    public String list(Model model) {
        var languages = languageService.findAll();
        model.addAttribute("words", wordService.findAll());
        model.addAttribute("languages", languages);
        model.addAttribute("languagesById", Lookup.byId(languages));
        return "admin/words";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("editing", wordService.getById(id));
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:" + LIST_URL;
        }
        return list(model);
    }

    @PostMapping
    public String create(@RequestParam(required = false) String text,
                         @RequestParam(required = false) Long languageId,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes,
                () -> "Слово «" + wordService.create(text, languageId).getText() + "» додано");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) String text,
                         @RequestParam(required = false) Long languageId,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes,
                () -> "Слово «" + wordService.update(id, text, languageId).getText() + "» оновлено");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> {
            wordService.delete(id);
            return "Слово разом з його перекладами видалено";
        });
    }
}
