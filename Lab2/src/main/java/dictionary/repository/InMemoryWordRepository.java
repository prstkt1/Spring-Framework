package dictionary.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import dictionary.model.Word;


@Repository
public class InMemoryWordRepository extends AbstractInMemoryRepository<Word> implements WordRepository {

    @Override
    public List<Word> findByLanguageId(Long languageId) {
        return stream().filter(w -> w.getLanguageId().equals(languageId)).collect(Collectors.toList());
    }

    @Override
    public Optional<Word> findByLanguageIdAndText(Long languageId, String text) {
        return stream()
                .filter(w -> w.getLanguageId().equals(languageId) && w.getText().equals(text))
                .findFirst();
    }

    @Override
    public boolean existsByLanguageId(Long languageId) {
        return stream().anyMatch(w -> w.getLanguageId().equals(languageId));
    }
}
