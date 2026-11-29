package dictionary.repository;

import java.util.List;
import java.util.Optional;

import dictionary.model.Identifiable;


public interface BaseRepository<T extends Identifiable> {

    List<T> findAll();

    Optional<T> findById(Long id);


    T save(T entity);

    void deleteById(Long id);
}
