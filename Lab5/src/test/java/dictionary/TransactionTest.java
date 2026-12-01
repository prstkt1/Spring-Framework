package dictionary;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

 
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TransactionTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions importEntries(String json) throws Exception {
        return mvc.perform(post("/api/v1/dictionaries/1/entries")
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private void assertCounts(int words, int translations) throws Exception {
        mvc.perform(get("/api/v1/words")).andExpect(jsonPath("$.totalElements").value(words));
        mvc.perform(get("/api/v1/translations")).andExpect(jsonPath("$.length()").value(translations));
    }

    @Test
    void commitsWholeBatch() throws Exception {
        importEntries("{\"entries\":[{\"source\":\"кіт\",\"targets\":[\"cat\"]}]}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.wordsCreated").value(2))
                .andExpect(jsonPath("$.translations.length()").value(1));
        assertCounts(16, 18);
    }

    @Test
    void invalidSecondEntryRollsBackFirst() throws Exception {
        importEntries("{\"entries\":[{\"source\":\"кіт\",\"targets\":[\"cat\"]},"
                + "{\"source\":\"пес\",\"targets\":[\" \"]}]}")
                .andExpect(status().isUnprocessableEntity());
        assertCounts(14, 17);
    }

    @Test
    void duplicateTranslationRollsBackBatch() throws Exception {
        importEntries("{\"entries\":[{\"source\":\"кіт\",\"targets\":[\"cat\",\"cat\"]}]}")
                .andExpect(status().isConflict());
        assertCounts(14, 17);
    }
}
