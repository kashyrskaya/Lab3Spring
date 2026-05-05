package lt.esdc.repository;

import lt.esdc.model.Potion;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbctemplate")
public class JdbcTemplatePotionDao implements PotionDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Potion> rowMapper = (rs, rowNum) -> new Potion(
            rs.getString("code"),
            rs.getString("name"),
            rs.getInt("power_level"),
            rs.getString("description"),
            rs.getString("alchemist_id")
    );

    public JdbcTemplatePotionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Potion> findAll() {
        return jdbcTemplate.query("SELECT * FROM potions", rowMapper);
    }

    @Override
    public Optional<Potion> findById(String code) {
        List<Potion> results = jdbcTemplate.query("SELECT * FROM potions WHERE code = ?", rowMapper, code);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Potion save(Potion potion) {
        if (existsById(potion.getCode())) {
            jdbcTemplate.update("UPDATE potions SET name=?, power_level=?, description=?, alchemist_id=? WHERE code=?",
                    potion.getName(), potion.getPowerLevel(), potion.getDescription(), potion.getAlchemistId(), potion.getCode());
        } else {
            jdbcTemplate.update("INSERT INTO potions (code, name, power_level, description, alchemist_id) VALUES (?, ?, ?, ?, ?)",
                    potion.getCode(), potion.getName(), potion.getPowerLevel(), potion.getDescription(), potion.getAlchemistId());
        }
        return potion;
    }

    @Override
    public void deleteById(String code) {
        jdbcTemplate.update("DELETE FROM potions WHERE code = ?", code);
    }

    @Override
    public boolean existsById(String code) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM potions WHERE code = ?", Integer.class, code);
        return count != null && count > 0;
    }

    @Override
    public boolean isEmpty() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM potions", Integer.class);
        return count == null || count == 0;
    }
}