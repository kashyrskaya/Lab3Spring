package lt.esdc.repository;

import lt.esdc.model.Alchemist;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbctemplate")
public class JdbcTemplateAlchemistDao implements AlchemistDao {

    private final JdbcTemplate jdbcTemplate;

    // Reusable RowMapper to map SQL results to Java objects
    private final RowMapper<Alchemist> rowMapper = (rs, rowNum) -> new Alchemist(
            rs.getString("id"),
            rs.getString("name"),
            rs.getInt("experience_level"),
            rs.getString("specialty")
    );

    public JdbcTemplateAlchemistDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Alchemist> findAll() {
        return jdbcTemplate.query("SELECT * FROM alchemists", rowMapper);
    }

    @Override
    public Optional<Alchemist> findById(String id) {
        List<Alchemist> results = jdbcTemplate.query("SELECT * FROM alchemists WHERE id = ?", rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Alchemist save(Alchemist alchemist) {
        if (existsById(alchemist.getId())) {
            jdbcTemplate.update("UPDATE alchemists SET name=?, experience_level=?, specialty=? WHERE id=?",
                    alchemist.getName(), alchemist.getExperienceLevel(), alchemist.getSpecialty(), alchemist.getId());
        } else {
            jdbcTemplate.update("INSERT INTO alchemists (id, name, experience_level, specialty) VALUES (?, ?, ?, ?)",
                    alchemist.getId(), alchemist.getName(), alchemist.getExperienceLevel(), alchemist.getSpecialty());
        }
        return alchemist;
    }

    @Override
    public void deleteById(String id) {
        jdbcTemplate.update("DELETE FROM alchemists WHERE id = ?", id);
    }

    @Override
    public boolean existsById(String id) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM alchemists WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }
}