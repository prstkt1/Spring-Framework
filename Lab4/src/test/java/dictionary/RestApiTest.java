package dictionary;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RestApiTest {

    private static final String MERGE = "application/merge-patch+json";
    private static final String JSON_PATCH = "application/json-patch+json";

    @Autowired
    private MockMvc mvc;

    @Test
    void wordCrud() throws Exception {
        String location = mvc.perform(post("/api/v1/words").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"кіт\",\"languageId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.text").value("кіт"));
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"пес\",\"languageId\":1}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.text").value("пес"));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void filteringAndPagination() throws Exception {
        mvc.perform(get("/api/v1/words").param("languageId", "2").param("size", "2").param("sort", "text,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].text").value("book"))
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.totalPages").value(3));
        mvc.perform(get("/api/v1/words").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/words").param("sort", "color")).andExpect(status().isBadRequest());
    }

    @Test
    void mergePatch() throws Exception {
        mvc.perform(patch("/api/v1/words/1").contentType(MERGE).content("{\"text\":\"вітаю\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("вітаю"))
                .andExpect(jsonPath("$.languageId").value(1));
        mvc.perform(patch("/api/v1/words/1").contentType(MERGE).content("{\"text\":null}"))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(patch("/api/v1/words/1").contentType(MERGE).content("{\"color\":\"red\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void jsonPatch() throws Exception {
        mvc.perform(patch("/api/v1/words/1").contentType(JSON_PATCH)
                        .content("[{\"op\":\"replace\",\"path\":\"/text\",\"value\":\"вітаю\"}]"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.text").value("вітаю"));
        mvc.perform(patch("/api/v1/words/1").contentType(JSON_PATCH)
                        .content("[{\"op\":\"test\",\"path\":\"/text\",\"value\":\"інше\"}]"))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/v1/words/1").contentType(JSON_PATCH).content("{\"op\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void errorStatuses() throws Exception {
        mvc.perform(get("/api/v1/words/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/words/9999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/words").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/words").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(post("/api/v1/words").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"hello\",\"languageId\":2}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/words").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"x\",\"languageId\":9999}"))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(delete("/api/v1/languages/1")).andExpect(status().isConflict());
    }

    @Test
    void openApiIsPublished() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/words/{id}'].patch.summary").exists());
    }
}
