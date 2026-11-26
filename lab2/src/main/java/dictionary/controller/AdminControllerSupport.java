package dictionary.controller;

import java.util.function.Supplier;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dictionary.exception.BusinessException;


abstract class AdminControllerSupport {


    protected String execute(String redirectUrl, RedirectAttributes redirectAttributes, Supplier<String> action) {
        try {
            redirectAttributes.addFlashAttribute("message", action.get());
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + redirectUrl;
    }
}
