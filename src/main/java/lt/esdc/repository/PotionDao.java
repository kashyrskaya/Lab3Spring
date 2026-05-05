package lt.esdc.repository;

import lt.esdc.model.Potion;
import java.util.List;
import java.util.Optional;

public interface PotionDao {
    List<Potion> findAll();
    Optional<Potion> findById(String code);
    Potion save(Potion potion);
    void deleteById(String code);
    boolean existsById(String code);
    boolean isEmpty();
}