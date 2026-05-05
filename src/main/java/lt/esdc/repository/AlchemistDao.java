package lt.esdc.repository;

import lt.esdc.model.Alchemist;
import java.util.List;
import java.util.Optional;

public interface AlchemistDao {
    List<Alchemist> findAll();
    Optional<Alchemist> findById(String id);
    Alchemist save(Alchemist alchemist);
    void deleteById(String id);
    boolean existsById(String id);
}