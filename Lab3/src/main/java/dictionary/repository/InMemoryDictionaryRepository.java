package dictionary.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import dictionary.model.Dictionary;


@Repository
public class InMemoryDictionaryRepository extends AbstractInMemoryRepository<Dictionary>
        implements DictionaryRepository {

    @Override
    public Optional<Dictionary> findBySourceLanguageIdAndTargetLanguageId(Long sourceLanguageId, Long targetLanguageId) {
        return stream()
                .filter(d -> d.getSourceLanguageId().equals(sourceLanguageId)
                        && d.getTargetLanguageId().equals(targetLanguageId))
                .findFirst();
    }

    @Override
    public boolean existsByLanguageId(Long languageId) {
        return stream().anyMatch(d -> d.getSourceLanguageId().equals(languageId)
                || d.getTargetLanguageId().equals(languageId));
    }
}
