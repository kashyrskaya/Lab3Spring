package lt.esdc.repository;

import lt.esdc.model.Alchemist;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbcclient")
public class JdbcClientAlchemistDao implements AlchemistDao {

    private final JdbcClient jdbcClient;

    public JdbcClientAlchemistDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<Alchemist> findAll() {
        return jdbcClient.sql("SELECT * FROM alchemists")
                .query((rs, rowNum) -> new Alchemist(
                        rs.getString("id"), rs.getString("name"),
                        rs.getInt("experience_level"), rs.getString("specialty")
                )).list();
    }

    @Override
    public Optional<Alchemist> findById(String id) {
        return jdbcClient.sql("SELECT * FROM alchemists WHERE id = :id")
                .param("id", id)
                .query((rs, rowNum) -> new Alchemist(
                        rs.getString("id"), rs.getString("name"),
                        rs.getInt("experience_level"), rs.getString("specialty")
                )).optional();
    }

    @Override
    public Alchemist save(Alchemist alchemist) {
        if (existsById(alchemist.getId())) {
            jdbcClient.sql("UPDATE alchemists SET name = :name, experience_level = :exp, specialty = :spec WHERE id = :id")
                    .param("name", alchemist.getName())
                    .param("exp", alchemist.getExperienceLevel())
                    .param("spec", alchemist.getSpecialty())
                    .param("id", alchemist.getId())
                    .update();
        } else {
            jdbcClient.sql("INSERT INTO alchemists (id, name, experience_level, specialty) VALUES (:id, :name, :exp, :spec)")
                    .param("id", alchemist.getId())
                    .param("name", alchemist.getName())
                    .param("exp", alchemist.getExperienceLevel())
                    .param("spec", alchemist.getSpecialty())
                    .update();
        }
        return alchemist;
    }

    @Override
    public void deleteById(String id) {
        jdbcClient.sql("DELETE FROM alchemists WHERE id = :id")
                .param("id", id)
                .update();
    }

    @Override
    public boolean existsById(String id) {
        Integer count = jdbcClient.sql("SELECT COUNT(*) FROM alchemists WHERE id = :id")
                .param("id", id)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }
}