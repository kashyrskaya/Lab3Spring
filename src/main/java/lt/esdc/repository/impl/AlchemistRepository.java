package lt.esdc.repository.impl;

import lt.esdc.model.Alchemist;
import lt.esdc.repository.AlchemistDao;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("inmemory")
public class AlchemistRepository implements AlchemistDao {

    private final Map<String, Alchemist> database = new ConcurrentHashMap<>();

    @Override
    public List<Alchemist> findAll() {
        return new ArrayList<>(database.values());
    }

    @Override
    public Optional<Alchemist> findById(String id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public Alchemist save(Alchemist alchemist) {
        database.put(alchemist.getId(), alchemist);
        return alchemist;
    }

    @Override
    public void deleteById(String id) {
        database.remove(id);
    }

    @Override
    public boolean existsById(String id) {
        return database.containsKey(id);
    }
}