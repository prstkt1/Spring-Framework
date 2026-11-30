package dictionary.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import dictionary.service.BeanScopeDemoService;


@Controller
public class BeanDemoController {

    private final BeanScopeDemoService demoService;

    public BeanDemoController(BeanScopeDemoService demoService) {
        this.demoService = demoService;
    }

    @GetMapping("/admin/beans")
    public String beans(Model model) {
        model.addAttribute("report", demoService.buildReport());
        return "admin/beans";
    }
}
