package dictionary.repository;

import java.util.Optional;

import dictionary.model.Language;

public interface LanguageRepository extends BaseRepository<Language> {


    Optional<Language> findByCode(String code);
}
