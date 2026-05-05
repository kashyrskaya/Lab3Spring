package lt.esdc.repository.impl;

import lt.esdc.model.Potion;
import lt.esdc.repository.PotionDao;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbc")
public class JdbcPotionDao implements PotionDao {

    private final DataSource dataSource;

    public JdbcPotionDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Potion> findAll() {
        List<Potion> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM potions")) {
            while (rs.next()) {
                result.add(new Potion(rs.getString("code"), rs.getString("name"),
                        rs.getInt("power_level"), rs.getString("description"), rs.getString("alchemist_id")));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return result;
    }

    @Override
    public Optional<Potion> findById(String code) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM potions WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Potion(rs.getString("code"), rs.getString("name"),
                            rs.getInt("power_level"), rs.getString("description"), rs.getString("alchemist_id")));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public Potion save(Potion potion) {
        if (existsById(potion.getCode())) {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE potions SET name=?, power_level=?, description=?, alchemist_id=? WHERE code=?")) {
                ps.setString(1, potion.getName());
                ps.setInt(2, potion.getPowerLevel());
                ps.setString(3, potion.getDescription());
                ps.setString(4, potion.getAlchemistId());
                ps.setString(5, potion.getCode());
                ps.executeUpdate();
            } catch (SQLException e) { throw new RuntimeException(e); }
        } else {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO potions (code, name, power_level, description, alchemist_id) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, potion.getCode());
                ps.setString(2, potion.getName());
                ps.setInt(3, potion.getPowerLevel());
                ps.setString(4, potion.getDescription());
                ps.setString(5, potion.getAlchemistId());
                ps.executeUpdate();
            } catch (SQLException e) { throw new RuntimeException(e); }
        }
        return potion;
    }

    @Override
    public void deleteById(String code) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM potions WHERE code = ?")) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean existsById(String code) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM potions WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean isEmpty() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM potions")) {
            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}