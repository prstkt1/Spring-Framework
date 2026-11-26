package dictionary;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import dictionary.service.DictionaryService;
import dictionary.service.LanguageService;

@SpringBootTest
@AutoConfigureMockMvc
class WebLayerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DictionaryService dictionaryService;
    @Autowired
    private LanguageService languageService;

    private String ukEnId() {
        return dictionaryService.findAll().stream()
                .filter(d -> d.getName().equals("Українсько-англійський"))
                .findFirst().orElseThrow().getId().toString();
    }

    @Test
    void pagesAreRendered() throws Exception {
        for (String url : new String[]{"/", "/translate", "/admin/languages", "/admin/dictionaries",
                "/admin/words", "/admin/translations", "/admin/beans"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    void translateByDictionaryShowsResultAndHistory() throws Exception {
        mvc.perform(get("/translate").param("dictionaryId", ukEnId()).param("word", "Привіт"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("hello")))
                .andExpect(content().string(containsString("Останні переклади")));
    }

    @Test
    void translateByLanguagesShowsResult() throws Exception {
        String en = languageService.findAll().stream().filter(l -> l.getCode().equals("en")).findFirst()
                .orElseThrow().getId().toString();
        String de = languageService.findAll().stream().filter(l -> l.getCode().equals("de")).findFirst()
                .orElseThrow().getId().toString();
        mvc.perform(get("/translate").param("fromId", en).param("toId", de).param("word", "thank you"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("danke")));
    }

    @Test
    void unknownWordShowsNotFoundMessage() throws Exception {
        mvc.perform(get("/translate").param("dictionaryId", ukEnId()).param("word", "щось"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Переклад не знайдено")));
    }

    @Test
    void adminCanCreateEditAndDeleteLanguage() throws Exception {
        mvc.perform(post("/admin/languages").param("code", "pl").param("name", "Польська"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("message"));

        String id = languageService.findAll().stream().filter(l -> l.getCode().equals("pl")).findFirst()
                .orElseThrow().getId().toString();

        mvc.perform(get("/admin/languages/" + id + "/edit"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Редагування мови")));

        mvc.perform(post("/admin/languages/" + id).param("code", "pl").param("name", "Польська мова"))
                .andExpect(flash().attributeExists("message"));

        mvc.perform(post("/admin/languages/" + id + "/delete"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    void businessErrorIsShownAsFlashMessage() throws Exception {
        mvc.perform(post("/admin/languages").param("code", "uk").param("name", "Дублікат"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }
}
