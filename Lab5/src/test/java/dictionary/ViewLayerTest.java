package dictionary;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import dictionary.service.DictionaryService;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ViewLayerTest {

    private static final String PAYLOAD = "\"><script>alert(1)</script>";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DictionaryService dictionaryService;

    private String ukEnId() {
        return dictionaryService.findAll().get(0).getId().toString();
    }

    private void assertTranslation(String word, String expected) throws Exception {
        mvc.perform(get("/translate").param("dictionaryId", ukEnId()).param("word", word))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(expected)));
    }

    @Test
    void switchChoosesViewByNumberOfTranslations() throws Exception {
        assertTranslation("щось", "Переклад не знайдено");
        assertTranslation("книга", "Переклад: <b>book</b>");
        assertTranslation("привіт", "Знайдено варіантів: <span>2</span>");
    }

    @Test
    void reflectedInputIsEscaped() throws Exception {
        mvc.perform(get("/translate").param("dictionaryId", ukEnId()).param("word", PAYLOAD))
                .andExpect(content().string(allOf(
                        not(containsString("<script>alert(1)")),
                        containsString("&lt;script&gt;alert(1)&lt;/script&gt;"))));
    }

    @Test
    void storedInputIsEscaped() throws Exception {
        mvc.perform(post("/admin/languages").param("code", "xx").param("name", PAYLOAD));
        mvc.perform(get("/admin/languages"))
                .andExpect(content().string(allOf(
                        not(containsString("<script>alert(1)")),
                        containsString("&lt;script&gt;alert(1)&lt;/script&gt;"))));
    }

    @Test
    void securityHeadersAreSent() throws Exception {
        mvc.perform(get("/"))
                .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }
}
