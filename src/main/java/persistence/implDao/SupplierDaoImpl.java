package persistence.implDao;

import models.Supplier;
import models.nullObjects.NullSupplier;
import persistence.commons.ConnectionProvider;
import persistence.commons.MissingDataException;
import persistence.dao.SupplierDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SupplierDaoImpl implements SupplierDao {
    private static final String SELECT =
            "SELECT id, business_name, tax_id, email, phone, address, active, created_at, updated_at "
                    + "FROM suppliers ";

    @Override
    public Supplier findbyID(Integer id) {
        return id == null ? NullSupplier.build() : findById(id.longValue());
    }

    @Override
    public Supplier findById(long id) {
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapSupplier(result) : NullSupplier.build();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Supplier> findAll() {
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + "ORDER BY business_name");
             ResultSet result = statement.executeQuery()) {
            List<Supplier> suppliers = new ArrayList<>();
            while (result.next()) {
                suppliers.add(mapSupplier(result));
            }
            return suppliers;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Supplier> findPage(String search, int offset, int limit) {
        String sql = SELECT + "WHERE (? IS NULL OR business_name LIKE ? OR tax_id LIKE ? "
                + "OR email LIKE ? OR phone LIKE ?) ORDER BY business_name LIMIT ? OFFSET ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setSearch(statement, search);
            statement.setInt(6, limit);
            statement.setInt(7, offset);
            try (ResultSet result = statement.executeQuery()) {
                List<Supplier> suppliers = new ArrayList<>();
                while (result.next()) {
                    suppliers.add(mapSupplier(result));
                }
                return suppliers;
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countFiltered(String search) {
        String sql = "SELECT COUNT(*) FROM suppliers WHERE (? IS NULL OR business_name LIKE ? "
                + "OR tax_id LIKE ? OR email LIKE ? OR phone LIKE ?)";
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
    public boolean taxIdExists(String taxId, long excludingId) {
        if (taxId == null || taxId.isBlank()) {
            return false;
        }
        String sql = "SELECT 1 FROM suppliers WHERE tax_id = ? AND id <> ? LIMIT 1";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, taxId);
            statement.setLong(2, excludingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int insert(Supplier supplier) {
        String sql = "INSERT INTO suppliers (business_name, tax_id, email, phone, address, active) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bindSupplier(statement, supplier);
            int inserted = statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    supplier.setId(keys.getLong(1));
                }
            }
            return inserted;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int update(Supplier supplier) {
        String sql = "UPDATE suppliers SET business_name = ?, tax_id = ?, email = ?, phone = ?, "
                + "address = ?, active = ? WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindSupplier(statement, supplier);
            statement.setLong(7, supplier.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int delete(Supplier supplier) {
        String sql = "UPDATE suppliers SET active = FALSE WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, supplier.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    private void bindSupplier(PreparedStatement statement, Supplier supplier) throws SQLException {
        statement.setString(1, supplier.getBusinessName());
        setNullable(statement, 2, supplier.getTaxId());
        setNullable(statement, 3, supplier.getEmail());
        setNullable(statement, 4, supplier.getPhone());
        setNullable(statement, 5, supplier.getAddress());
        statement.setBoolean(6, supplier.isActive());
    }

    private void setNullable(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    private void setSearch(PreparedStatement statement, String search) throws SQLException {
        if (search == null) {
            for (int i = 1; i <= 5; i++) {
                statement.setNull(i, Types.VARCHAR);
            }
        } else {
            statement.setString(1, search);
            String pattern = "%" + search + "%";
            for (int i = 2; i <= 5; i++) {
                statement.setString(i, pattern);
            }
        }
    }

    private Supplier mapSupplier(ResultSet result) throws SQLException {
        return new Supplier(result.getLong("id"), result.getString("business_name"),
                result.getString("tax_id"), result.getString("email"), result.getString("phone"),
                result.getString("address"), result.getBoolean("active"),
                result.getTimestamp("created_at").toLocalDateTime(),
                result.getTimestamp("updated_at").toLocalDateTime());
    }
}
