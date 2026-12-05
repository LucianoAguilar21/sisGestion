package persistence.implDao;

import models.Category;
import models.nullObjects.NullCategory;
import persistence.commons.ConnectionProvider;
import persistence.commons.MissingDataException;
import persistence.dao.CategoryDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CategoryDaoImpl implements CategoryDao {
    private static final String SELECT = "SELECT id, name, description, active, created_at FROM categories ";

    @Override
    public Category findbyID(Integer id) {
        return id == null ? NullCategory.build() : findById(id);
    }

    @Override
    public Category findById(int id) {
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapCategory(result) : NullCategory.build();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Category> findAll() {
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY name");
             ResultSet result = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (result.next()) {
                categories.add(mapCategory(result));
            }
            return categories;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Category> findPage(String search, int offset, int limit) {
        String sql = SELECT + "WHERE (? IS NULL OR name LIKE ? OR description LIKE ?) "
                + "ORDER BY name LIMIT ? OFFSET ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setSearch(statement, search);
            statement.setInt(4, limit);
            statement.setInt(5, offset);
            try (ResultSet result = statement.executeQuery()) {
                List<Category> categories = new ArrayList<>();
                while (result.next()) {
                    categories.add(mapCategory(result));
                }
                return categories;
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countFiltered(String search) {
        String sql = "SELECT COUNT(*) FROM categories WHERE (? IS NULL OR name LIKE ? OR description LIKE ?)";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setSearch(statement, search);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countAll() {
        return countFiltered(null);
    }

    @Override
    public boolean nameExists(String name, int excludingId) {
        String sql = "SELECT 1 FROM categories WHERE name = ? AND id <> ? LIMIT 1";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setInt(2, excludingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Category> findActive() {
        String sql = SELECT + "WHERE active = TRUE ORDER BY name";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (result.next()) {
                categories.add(mapCategory(result));
            }
            return categories;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int insert(Category category) {
        String sql = "INSERT INTO categories (name, description, active) VALUES (?, ?, ?)";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setCategory(statement, category);
            int inserted = statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    category.setId(keys.getInt(1));
                }
            }
            return inserted;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int update(Category category) {
        String sql = "UPDATE categories SET name = ?, description = ?, active = ? WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setCategory(statement, category);
            statement.setInt(4, category.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int delete(Category category) {
        String sql = "UPDATE categories SET active = FALSE WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, category.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    private void setCategory(PreparedStatement statement, Category category) throws SQLException {
        statement.setString(1, category.getName());
        if (category.getDescription() == null || category.getDescription().isBlank()) {
            statement.setNull(2, Types.VARCHAR);
        } else {
            statement.setString(2, category.getDescription());
        }
        statement.setBoolean(3, category.isActive());
    }

    private void setSearch(PreparedStatement statement, String search) throws SQLException {
        if (search == null) {
            statement.setNull(1, Types.VARCHAR);
            statement.setNull(2, Types.VARCHAR);
            statement.setNull(3, Types.VARCHAR);
        } else {
            statement.setString(1, search);
            statement.setString(2, "%" + search + "%");
            statement.setString(3, "%" + search + "%");
        }
    }

    private Category mapCategory(ResultSet result) throws SQLException {
        return new Category(result.getInt("id"), result.getString("name"), result.getString("description"),
                result.getBoolean("active"), result.getTimestamp("created_at").toLocalDateTime());
    }
}
