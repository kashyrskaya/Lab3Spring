package lt.esdc.repository.impl;

import lt.esdc.model.Potion;
import lt.esdc.repository.PotionDao;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("inmemory")
public class PotionRepository implements PotionDao {

    // Requirement: Use List or Map to store data in the repository
    private final Map<String, Potion> database = new ConcurrentHashMap<>();

    @Override
    public List<Potion> findAll() {
        return new ArrayList<>(database.values());
    }

    @Override
    public Optional<Potion> findById(String code) {
        return Optional.ofNullable(database.get(code));
    }

    @Override
    public Potion save(Potion potion) {
        database.put(potion.getCode(), potion);
        return potion;
    }

    @Override
    public void deleteById(String code) {
        database.remove(code);
    }

    @Override
    public boolean existsById(String code) {
        return database.containsKey(code);
    }

    @Override
    public boolean isEmpty() {
        return database.isEmpty();
    }
}