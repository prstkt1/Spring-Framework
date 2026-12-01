package dictionary.repository;


import java.util.List;
import java.util.Optional;

public interface CrudDao<T> {

 
    Long create(T entity);

    Optional<T> read(Long id);

    List<T> findAll();

 
    boolean update(T entity);

 
    boolean delete(Long id);
}
