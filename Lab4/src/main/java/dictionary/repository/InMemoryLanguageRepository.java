package dictionary.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import dictionary.model.Language;


@Repository
public class InMemoryLanguageRepository extends AbstractInMemoryRepository<Language> implements LanguageRepository {

    @Override
    public Optional<Language> findByCode(String code) {
        return stream().filter(l -> l.getCode().equalsIgnoreCase(code)).findFirst();
    }
}
