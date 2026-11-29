package dictionary.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import dictionary.model.Identifiable;


public abstract class AbstractInMemoryRepository<T extends Identifiable> implements BaseRepository<T> {

    private final Map<Long, T> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public List<T> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Identifiable::getId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<T> findById(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(storage.get(id));
    }

    @Override
    public T save(T entity) {
        if (entity.getId() == null) {
            entity.setId(sequence.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void deleteById(Long id) {
        if (id != null) {
            storage.remove(id);
        }
    }


    protected Stream<T> stream() {
        return findAll().stream();
    }
}
