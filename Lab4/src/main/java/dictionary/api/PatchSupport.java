package dictionary.api;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import dictionary.exception.BusinessException;

/** Часткове оновлення: JSON Patch (RFC 6902) та JSON Merge Patch (RFC 7386). */
@Component
public class PatchSupport {

    public static final String JSON_PATCH = "application/json-patch+json";
    public static final String MERGE_PATCH = "application/merge-patch+json";

    private final ObjectMapper mapper;

    public PatchSupport(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    /** Накладає патч на копію поточного представлення; оригінал не змінюється. */
    public <T> T apply(T current, JsonNode patch, MediaType contentType, Class<T> type) {
        JsonNode source = mapper.valueToTree(current);
        JsonNode patched = MediaType.valueOf(JSON_PATCH).equalsTypeAndSubtype(contentType)
                ? applyJsonPatch(source, patch)
                : applyMergePatch(source, patch);
        try {
            T result = mapper.readerFor(type)
                    .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .readValue(patched);
            if (result == null) {
                throw new BusinessException("Після застосування патча ресурс порожній");
            }
            return result;
        } catch (IOException e) {
            throw new BusinessException("Після застосування патча ресурс має неприпустимі поля або типи");
        }
    }

    private JsonNode applyJsonPatch(JsonNode source, JsonNode patch) {
        JsonPatch operations;
        try {
            operations = JsonPatch.fromJson(patch);
        } catch (IOException e) {
            throw new InvalidRequestException("Документ не відповідає формату JSON Patch (RFC 6902)");
        }
        try {
            return operations.apply(source);
        } catch (JsonPatchException e) {
            throw new PatchConflictException("Не вдалося застосувати JSON Patch: " + e.getMessage());
        }
    }

    private JsonNode applyMergePatch(JsonNode source, JsonNode patch) {
        if (!patch.isObject()) {
            throw new InvalidRequestException("JSON Merge Patch для цього ресурсу має бути JSON-об'єктом");
        }
        try {
            return JsonMergePatch.fromJson(patch).apply(source);
        } catch (JsonPatchException e) {
            throw new InvalidRequestException("Некоректний JSON Merge Patch: " + e.getMessage());
        }
    }
}
