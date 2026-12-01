package dictionary.service;

import java.util.List;

import dictionary.model.Translation;

public interface DictionaryImportService {

    record Entry(String source, List<String> targets) {
    }

    record ImportResult(Long dictionaryId, int wordsCreated, List<Translation> translations) {
    }

    ImportResult importEntries(Long dictionaryId, List<Entry> entries);
}
