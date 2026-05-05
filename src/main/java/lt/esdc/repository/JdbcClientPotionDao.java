package lt.esdc.repository;

import lt.esdc.model.Potion;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbcclient")
public class JdbcClientPotionDao implements PotionDao {

    private final JdbcClient jdbcClient;

    public JdbcClientPotionDao(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<Potion> findAll() {
        return jdbcClient.sql("SELECT * FROM potions")
                .query((rs, rowNum) -> new Potion(
                        rs.getString("code"), rs.getString("name"),
                        rs.getInt("power_level"), rs.getString("description"),
                        rs.getString("alchemist_id")
                )).list();
    }

    @Override
    public Optional<Potion> findById(String code) {
        return jdbcClient.sql("SELECT * FROM potions WHERE code = :code")
                .param("code", code)
                .query((rs, rowNum) -> new Potion(
                        rs.getString("code"), rs.getString("name"),
                        rs.getInt("power_level"), rs.getString("description"),
                        rs.getString("alchemist_id")
                )).optional();
    }

    @Override
    public Potion save(Potion potion) {
        if (existsById(potion.getCode())) {
            jdbcClient.sql("UPDATE potions SET name = :name, power_level = :power, description = :desc, alchemist_id = :alchemistId WHERE code = :code")
                    .param("name", potion.getName())
                    .param("power", potion.getPowerLevel())
                    .param("desc", potion.getDescription())
                    .param("alchemistId", potion.getAlchemistId())
                    .param("code", potion.getCode())
                    .update();
        } else {
            jdbcClient.sql("INSERT INTO potions (code, name, power_level, description, alchemist_id) VALUES (:code, :name, :power, :desc, :alchemistId)")
                    .param("code", potion.getCode())
                    .param("name", potion.getName())
                    .param("power", potion.getPowerLevel())
                    .param("desc", potion.getDescription())
                    .param("alchemistId", potion.getAlchemistId())
                    .update();
        }
        return potion;
    }

    @Override
    public void deleteById(String code) {
        jdbcClient.sql("DELETE FROM potions WHERE code = :code")
                .param("code", code)
                .update();
    }

    @Override
    public boolean existsById(String code) {
        Integer count = jdbcClient.sql("SELECT COUNT(*) FROM potions WHERE code = :code")
                .param("code", code)
                .query(Integer.class)
                .single();
        return count != null && count > 0;
    }

    @Override
    public boolean isEmpty() {
        Integer count = jdbcClient.sql("SELECT COUNT(*) FROM potions")
                .query(Integer.class)
                .single();
        return count == null || count == 0;
    }
}