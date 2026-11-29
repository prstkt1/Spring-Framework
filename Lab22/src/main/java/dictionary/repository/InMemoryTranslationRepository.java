package dictionary.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import dictionary.model.Translation;


@Repository
public class InMemoryTranslationRepository extends AbstractInMemoryRepository<Translation>
        implements TranslationRepository {

    @Override
    public List<Translation> findByDictionaryIdAndSourceWordId(Long dictionaryId, Long sourceWordId) {
        return stream()
                .filter(t -> t.getDictionaryId().equals(dictionaryId) && t.getSourceWordId().equals(sourceWordId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Translation> findByDictionaryIdAndSourceWordIdAndTargetWordId(
            Long dictionaryId, Long sourceWordId, Long targetWordId) {
        return stream()
                .filter(t -> t.getDictionaryId().equals(dictionaryId)
                        && t.getSourceWordId().equals(sourceWordId)
                        && t.getTargetWordId().equals(targetWordId))
                .findFirst();
    }

    @Override
    public boolean existsByDictionaryId(Long dictionaryId) {
        return stream().anyMatch(t -> t.getDictionaryId().equals(dictionaryId));
    }

    @Override
    public boolean existsByWordId(Long wordId) {
        return stream().anyMatch(t -> t.getSourceWordId().equals(wordId) || t.getTargetWordId().equals(wordId));
    }

    @Override
    public void deleteByDictionaryId(Long dictionaryId) {
        stream().filter(t -> t.getDictionaryId().equals(dictionaryId))
                .map(Translation::getId)
                .collect(Collectors.toList())
                .forEach(this::deleteById);
    }

    @Override
    public void deleteByWordId(Long wordId) {
        stream().filter(t -> t.getSourceWordId().equals(wordId) || t.getTargetWordId().equals(wordId))
                .map(Translation::getId)
                .collect(Collectors.toList())
                .forEach(this::deleteById);
    }
}
