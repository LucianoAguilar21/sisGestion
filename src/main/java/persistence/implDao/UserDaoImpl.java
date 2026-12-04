package persistence.implDao;

import models.Role;
import models.User;
import models.nullObjects.NullUser;
import persistence.commons.ConnectionProvider;
import persistence.commons.MissingDataException;
import persistence.dao.UserDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {
    private static final String USER_SELECT =
            "SELECT u.id, u.name, u.email, u.password_hash, u.active, r.id AS role_id, "
                    + "r.name AS role_name, r.description AS role_description, u.created_at, u.updated_at "
                    + "FROM users u JOIN roles r ON r.id = u.role_id ";

    @Override
    public User findByEmail(String email) {
        String sql = USER_SELECT + "WHERE u.email = ? AND u.active = TRUE";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapUser(result) : NullUser.build();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public boolean userExists(String email) {
        return emailExists(email, 0);
    }

    @Override
    public boolean emailExists(String email, long excludingId) {
        String sql = "SELECT 1 FROM users WHERE email = ? AND id <> ? LIMIT 1";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setLong(2, excludingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public User findbyID(Integer id) {
        return id == null ? NullUser.build() : findById(id.longValue());
    }

    @Override
    public User findById(long id) {
        String sql = USER_SELECT + "WHERE u.id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapUser(result) : NullUser.build();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = USER_SELECT + "ORDER BY u.id";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (result.next()) {
                users.add(mapUser(result));
            }
            return users;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<User> findPage(String search, int offset, int limit) {
        String sql = USER_SELECT + "WHERE (? IS NULL OR u.name LIKE ? OR u.email LIKE ? OR r.name LIKE ?) "
                + "ORDER BY u.id LIMIT ? OFFSET ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (search == null) {
                statement.setNull(1, Types.VARCHAR);
                statement.setNull(2, Types.VARCHAR);
                statement.setNull(3, Types.VARCHAR);
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(1, search);
                statement.setString(2, "%" + search + "%");
                statement.setString(3, "%" + search + "%");
                statement.setString(4, "%" + search + "%");
            }
            statement.setInt(5, limit);
            statement.setInt(6, offset);
            try (ResultSet result = statement.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (result.next()) {
                    users.add(mapUser(result));
                }
                return users;
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countFiltered(String search) {
        String sql = "SELECT COUNT(*) FROM users u JOIN roles r ON r.id = u.role_id "
                + "WHERE (? IS NULL OR u.name LIKE ? OR u.email LIKE ? OR r.name LIKE ?)";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (search == null) {
                statement.setNull(1, Types.VARCHAR);
                statement.setNull(2, Types.VARCHAR);
                statement.setNull(3, Types.VARCHAR);
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(1, search);
                statement.setString(2, "%" + search + "%");
                statement.setString(3, "%" + search + "%");
                statement.setString(4, "%" + search + "%");
            }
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
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Role> findRoles() {
        String sql = "SELECT id, name, description FROM roles ORDER BY name";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Role> roles = new ArrayList<>();
            while (result.next()) {
                roles.add(new Role(result.getInt("id"), result.getString("name"),
                        result.getString("description")));
            }
            return roles;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int insert(User user) {
        String sql = "INSERT INTO users (role_id, name, email, password_hash) "
                + "SELECT id, ?, ?, ? FROM roles WHERE name = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole().getName());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int update(User user) {
        String sql = "UPDATE users SET role_id = (SELECT id FROM roles WHERE name = ?), "
                + "name = ?, email = ?, password_hash = COALESCE(?, password_hash), active = ? WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getRole().getName());
            statement.setString(2, user.getName());
            statement.setString(3, user.getEmail());
            if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4, user.getPasswordHash());
            }
            statement.setBoolean(5, user.isActive());
            statement.setLong(6, user.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int delete(User user) {
        String sql = "UPDATE users SET active = FALSE WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    private User mapUser(ResultSet result) throws SQLException {
        Role role = new Role(result.getInt("role_id"), result.getString("role_name"),
                result.getString("role_description"));
        return new User(result.getLong("id"), result.getString("name"), result.getString("email"),
                result.getString("password_hash"), role, result.getBoolean("active"),
                result.getTimestamp("created_at").toLocalDateTime(),
                result.getTimestamp("updated_at").toLocalDateTime());
    }
}
