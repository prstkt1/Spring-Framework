package dictionary.service;

import java.util.List;

import dictionary.model.Language;

public interface LanguageService {

    List<Language> findAll();

    Language requireReference(Long id);

    Language getById(Long id);

    Language create(String code, String name);

    Language update(Long id, String code, String name);

    void delete(Long id);
}
