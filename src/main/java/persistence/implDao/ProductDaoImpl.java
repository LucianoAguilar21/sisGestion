package persistence.implDao;

import models.Category;
import models.Product;
import models.TaxRate;
import models.nullObjects.NullProduct;
import persistence.commons.ConnectionProvider;
import persistence.commons.MissingDataException;
import persistence.dao.ProductDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductDaoImpl implements ProductDao {
    private static final String PRODUCT_SELECT =
            "SELECT p.id, p.category_id, c.name AS category_name, p.tax_rate_id, "
                    + "tr.name AS tax_rate_name, tr.rate AS tax_rate, p.code, p.name, p.description, "
                    + "p.sale_price_net, p.min_stock, COALESCE(i.stock, 0) AS stock, p.active, "
                    + "p.created_at, p.updated_at "
                    + "FROM products p "
                    + "JOIN categories c ON c.id = p.category_id "
                    + "JOIN tax_rates tr ON tr.id = p.tax_rate_id "
                    + "LEFT JOIN inventory i ON i.product_id = p.id ";

    @Override
    public Product findbyID(Integer id) {
        return id == null ? NullProduct.build() : findById(id.longValue());
    }

    @Override
    public Product findById(long id) {
        String sql = PRODUCT_SELECT + "WHERE p.id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapProduct(result) : NullProduct.build();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = PRODUCT_SELECT + "ORDER BY p.id";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (result.next()) {
                products.add(mapProduct(result));
            }
            return products;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countAll() {
        return countFiltered(null, null, null);
    }

    @Override
    public List<Product> findPage(String name, String code, Long id, int offset, int limit) {
        String sql = PRODUCT_SELECT + "WHERE (? IS NULL OR p.name LIKE ?) "
                + "AND (? IS NULL OR p.code LIKE ?) AND (? IS NULL OR p.id = ?) "
                + "ORDER BY p.id LIMIT ? OFFSET ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setFilters(statement, name, code, id);
            statement.setInt(7, limit);
            statement.setInt(8, offset);
            try (ResultSet result = statement.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (result.next()) {
                    products.add(mapProduct(result));
                }
                return products;
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countFiltered(String name, String code, Long id) {
        String sql = "SELECT COUNT(*) FROM products p WHERE (? IS NULL OR p.name LIKE ?) "
                + "AND (? IS NULL OR p.code LIKE ?) AND (? IS NULL OR p.id = ?)";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setFilters(statement, name, code, id);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public boolean codeExists(String code, long excludingId) {
        String sql = "SELECT 1 FROM products WHERE code = ? AND id <> ? LIMIT 1";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setLong(2, excludingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Category> findActiveCategories() {
        String sql = "SELECT id, name, description FROM categories WHERE active = TRUE ORDER BY name";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (result.next()) {
                categories.add(new Category(result.getInt("id"), result.getString("name"),
                        result.getString("description")));
            }
            return categories;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<TaxRate> findActiveTaxRates() {
        String sql = "SELECT id, code, name, rate FROM tax_rates WHERE active = TRUE ORDER BY rate";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<TaxRate> rates = new ArrayList<>();
            while (result.next()) {
                rates.add(new TaxRate(result.getInt("id"), result.getString("code"),
                        result.getString("name"), result.getBigDecimal("rate")));
            }
            return rates;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int insert(Product product) {
        String insertProduct = "INSERT INTO products "
                + "(category_id, tax_rate_id, code, name, description, sale_price_net, min_stock, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String insertInventory = "INSERT INTO inventory (product_id, stock, average_cost_net) VALUES (?, 0, 0)";
        try (Connection connection = ConnectionProvider.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(insertProduct, Statement.RETURN_GENERATED_KEYS)) {
                bindProduct(statement, product);
                int inserted = statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se generó el identificador del producto.");
                    }
                    long productId = keys.getLong(1);
                    try (PreparedStatement inventory = connection.prepareStatement(insertInventory)) {
                        inventory.setLong(1, productId);
                        inventory.executeUpdate();
                    }
                    product.setId(productId);
                }
                connection.commit();
                return inserted;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int update(Product product) {
        String sql = "UPDATE products SET category_id = ?, tax_rate_id = ?, code = ?, name = ?, "
                + "description = ?, sale_price_net = ?, min_stock = ?, active = ? WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProduct(statement, product);
            statement.setLong(9, product.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int delete(Product product) {
        String sql = "UPDATE products SET active = FALSE WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, product.getId());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    private void bindProduct(PreparedStatement statement, Product product) throws SQLException {
        statement.setInt(1, product.getCategoryId());
        statement.setInt(2, product.getTaxRateId());
        statement.setString(3, product.getCode());
        statement.setString(4, product.getName());
        if (product.getDescription() == null || product.getDescription().isBlank()) {
            statement.setNull(5, Types.VARCHAR);
        } else {
            statement.setString(5, product.getDescription());
        }
        statement.setBigDecimal(6, product.getSalePriceNet());
        statement.setBigDecimal(7, product.getMinStock());
        statement.setBoolean(8, product.isActive());
    }

    private void setFilters(PreparedStatement statement, String name, String code, Long id) throws SQLException {
        setStringFilter(statement, 1, 2, name);
        setStringFilter(statement, 3, 4, code);
        if (id == null) {
            statement.setNull(5, Types.BIGINT);
            statement.setNull(6, Types.BIGINT);
        } else {
            statement.setLong(5, id);
            statement.setLong(6, id);
        }
    }

    private void setStringFilter(PreparedStatement statement, int valueIndex, int likeIndex, String value)
            throws SQLException {
        if (value == null) {
            statement.setNull(valueIndex, Types.VARCHAR);
            statement.setNull(likeIndex, Types.VARCHAR);
        } else {
            statement.setString(valueIndex, value);
            statement.setString(likeIndex, "%" + value + "%");
        }
    }

    private Product mapProduct(ResultSet result) throws SQLException {
        return new Product(
                result.getLong("id"),
                result.getInt("category_id"),
                result.getString("category_name"),
                result.getInt("tax_rate_id"),
                result.getString("tax_rate_name"),
                result.getBigDecimal("tax_rate"),
                result.getString("code"),
                result.getString("name"),
                result.getString("description"),
                result.getBigDecimal("sale_price_net"),
                result.getBigDecimal("min_stock"),
                result.getBigDecimal("stock"),
                result.getBoolean("active"),
                result.getTimestamp("created_at").toLocalDateTime(),
                result.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}
