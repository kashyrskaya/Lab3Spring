package lt.esdc.service;

import lt.esdc.exception.AlchemistAlreadyExistsException;
import lt.esdc.exception.AlchemistNotFoundException;
import lt.esdc.model.Alchemist;
import lt.esdc.repository.AlchemistDao;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlchemistService {

    private final AlchemistDao repository;

    public AlchemistService(AlchemistDao repository) {
        this.repository = repository;
    }

    public List<Alchemist> getAllAlchemists() {
        return repository.findAll();
    }

    public Alchemist getAlchemistById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new AlchemistNotFoundException("Alchemist with ID " + id + " not found."));
    }

    public Alchemist createAlchemist(Alchemist alchemist) {
        if (repository.existsById(alchemist.getId())) {
            throw new AlchemistAlreadyExistsException("Alchemist with ID " + alchemist.getId() + " already exists!");
        }
        return repository.save(alchemist);
    }

    public Alchemist updateAlchemist(String id, Alchemist alchemist) {
        if (!repository.existsById(id)) {
            throw new AlchemistNotFoundException("Cannot update: Alchemist with ID " + id + " not found.");
        }
        alchemist.setId(id);
        return repository.save(alchemist);
    }

    public void deleteAlchemist(String id) {
        if (!repository.existsById(id)) {
            throw new AlchemistNotFoundException("Cannot delete: Alchemist with ID " + id + " not found.");
        }
        repository.deleteById(id);
    }
}