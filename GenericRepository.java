import java.util.List;
import java.util.Optional;

public interface GenericRepository<T, ID> {
    void create(T entity);
    Optional<T> read(ID id);
    void update(T entity);
    void delete(ID id);
}