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


@Controller
@RequestMapping("/admin/languages")
public class AdminLanguageController extends AdminControllerSupport {

    private static final String LIST_URL = "/admin/languages";

    private final LanguageService languageService;

    public AdminLanguageController(LanguageService languageService) {
        this.languageService = languageService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("languages", languageService.findAll());
        return "admin/languages";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("editing", languageService.getById(id));
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:" + LIST_URL;
        }
        return list(model);
    }

    @PostMapping
    public String create(@RequestParam(required = false) String code,
                         @RequestParam(required = false) String name,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes,
                () -> "Мову «" + languageService.create(code, name).getName() + "» додано");
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) String code,
                         @RequestParam(required = false) String name,
                         RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes,
                () -> "Мову «" + languageService.update(id, code, name).getName() + "» оновлено");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return execute(LIST_URL, redirectAttributes, () -> {
            languageService.delete(id);
            return "Мову видалено";
        });
    }
}
