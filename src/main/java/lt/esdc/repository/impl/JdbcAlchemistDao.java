package lt.esdc.repository.impl;

import lt.esdc.model.Alchemist;
import lt.esdc.repository.AlchemistDao;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbc")
public class JdbcAlchemistDao implements AlchemistDao {

    private final DataSource dataSource;

    public JdbcAlchemistDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Alchemist> findAll() {
        List<Alchemist> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM alchemists")) {
            while (rs.next()) {
                result.add(new Alchemist(rs.getString("id"), rs.getString("name"),
                        rs.getInt("experience_level"), rs.getString("specialty")));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return result;
    }

    @Override
    public Optional<Alchemist> findById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM alchemists WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Alchemist(rs.getString("id"), rs.getString("name"),
                            rs.getInt("experience_level"), rs.getString("specialty")));
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public Alchemist save(Alchemist alchemist) {
        if (existsById(alchemist.getId())) {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE alchemists SET name=?, experience_level=?, specialty=? WHERE id=?")) {
                ps.setString(1, alchemist.getName());
                ps.setInt(2, alchemist.getExperienceLevel());
                ps.setString(3, alchemist.getSpecialty());
                ps.setString(4, alchemist.getId());
                ps.executeUpdate();
            } catch (SQLException e) { throw new RuntimeException(e); }
        } else {
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO alchemists (id, name, experience_level, specialty) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, alchemist.getId());
                ps.setString(2, alchemist.getName());
                ps.setInt(3, alchemist.getExperienceLevel());
                ps.setString(4, alchemist.getSpecialty());
                ps.executeUpdate();
            } catch (SQLException e) { throw new RuntimeException(e); }
        }
        return alchemist;
    }

    @Override
    public void deleteById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM alchemists WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean existsById(String id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM alchemists WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}