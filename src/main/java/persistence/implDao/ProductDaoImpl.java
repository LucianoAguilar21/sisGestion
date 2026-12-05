package persistence.implDao;

import models.BarCode;
import models.Category;
import models.Product;
import models.Supplier;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductDaoImpl implements ProductDao {
    private static final String PRODUCT_SELECT =
            "SELECT p.id, p.supplier_id, s.business_name AS supplier_name, s.tax_id AS supplier_tax_id, "
                    + "s.email AS supplier_email, s.phone AS supplier_phone, s.address AS supplier_address, "
                    + "s.active AS supplier_active, s.created_at AS supplier_created_at, "
                    + "s.updated_at AS supplier_updated_at, "
                    + "p.category_id, c.name AS category_name, p.tax_rate_id, "
                    + "tr.name AS tax_rate_name, tr.rate AS tax_rate, p.code, p.name, p.description, "
                    + "p.sale_price_net, p.min_stock, COALESCE(i.stock, 0) AS stock, p.active, "
                    + "p.created_at, p.updated_at "
                    + "FROM products p "
                    + "JOIN suppliers s ON s.id = p.supplier_id "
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
        Product product;
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return NullProduct.build();
                }
                product = mapProduct(result);
            }
            loadBarCodes(connection, List.of(product));
            return product;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = PRODUCT_SELECT + "ORDER BY p.id";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            List<Product> products = new ArrayList<>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    products.add(mapProduct(result));
                }
            }
            loadBarCodes(connection, products);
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
                + "AND (? IS NULL OR p.code LIKE ? OR EXISTS "
                + "(SELECT 1 FROM product_barcodes pb JOIN bar_codes bc ON bc.id = pb.bar_code_id "
                + "WHERE pb.product_id = p.id AND bc.code LIKE ?)) "
                + "AND (? IS NULL OR p.id = ?) ORDER BY p.id LIMIT ? OFFSET ?";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setFilters(statement, name, code, id);
            statement.setInt(8, limit);
            statement.setInt(9, offset);
            List<Product> products = new ArrayList<>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    products.add(mapProduct(result));
                }
            }
            loadBarCodes(connection, products);
            return products;
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countFiltered(String name, String code, Long id) {
        String sql = "SELECT COUNT(*) FROM products p WHERE (? IS NULL OR p.name LIKE ?) "
                + "AND (? IS NULL OR p.code LIKE ? OR EXISTS "
                + "(SELECT 1 FROM product_barcodes pb JOIN bar_codes bc ON bc.id = pb.bar_code_id "
                + "WHERE pb.product_id = p.id AND bc.code LIKE ?)) "
                + "AND (? IS NULL OR p.id = ?)";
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
    public boolean barCodeExistsForOtherProduct(String code, long excludingProductId) {
        String sql = "SELECT 1 FROM bar_codes bc JOIN product_barcodes pb ON pb.bar_code_id = bc.id "
                + "WHERE bc.code = ? AND pb.product_id <> ? LIMIT 1";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setLong(2, excludingProductId);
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
    public List<Supplier> findSuppliersForProduct(Long selectedSupplierId) {
        String sql = "SELECT id, business_name, tax_id, email, phone, address, active, created_at, updated_at "
                + "FROM suppliers WHERE active = TRUE OR id = ? ORDER BY business_name";
        try (Connection connection = ConnectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (selectedSupplierId == null) {
                statement.setNull(1, Types.BIGINT);
            } else {
                statement.setLong(1, selectedSupplierId);
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Supplier> suppliers = new ArrayList<>();
                while (result.next()) {
                    suppliers.add(new Supplier(result.getLong("id"), result.getString("business_name"),
                            result.getString("tax_id"), result.getString("email"), result.getString("phone"),
                            result.getString("address"), result.getBoolean("active"),
                            result.getTimestamp("created_at").toLocalDateTime(),
                            result.getTimestamp("updated_at").toLocalDateTime()));
                }
                return suppliers;
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int insert(Product product) {
        String insertProduct = "INSERT INTO products "
                + "(supplier_id, category_id, tax_rate_id, code, name, description, sale_price_net, min_stock, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
                    replaceBarCodes(connection, productId, product.getBarCodes());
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
        String sql = "UPDATE products SET supplier_id = ?, category_id = ?, tax_rate_id = ?, code = ?, name = ?, "
                + "description = ?, sale_price_net = ?, min_stock = ?, active = ? WHERE id = ?";
        try (Connection connection = ConnectionProvider.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bindProduct(statement, product);
                statement.setLong(10, product.getId());
                int updated = statement.executeUpdate();
                replaceBarCodes(connection, product.getId(), product.getBarCodes());
                connection.commit();
                return updated;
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
        statement.setLong(1, product.getSupplierId());
        statement.setInt(2, product.getCategoryId());
        statement.setInt(3, product.getTaxRateId());
        statement.setString(4, product.getCode());
        statement.setString(5, product.getName());
        if (product.getDescription() == null || product.getDescription().isBlank()) {
            statement.setNull(6, Types.VARCHAR);
        } else {
            statement.setString(6, product.getDescription());
        }
        statement.setBigDecimal(7, product.getSalePriceNet());
        statement.setBigDecimal(8, product.getMinStock());
        statement.setBoolean(9, product.isActive());
    }

    private void setFilters(PreparedStatement statement, String name, String code, Long id) throws SQLException {
        setStringFilter(statement, 1, 2, name);
        setStringFilter(statement, 3, 4, code);
        if (code == null) {
            statement.setNull(5, Types.VARCHAR);
        } else {
            statement.setString(5, "%" + code + "%");
        }
        if (id == null) {
            statement.setNull(6, Types.BIGINT);
            statement.setNull(7, Types.BIGINT);
        } else {
            statement.setLong(6, id);
            statement.setLong(7, id);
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

    private void replaceBarCodes(Connection connection, long productId, List<BarCode> barCodes)
            throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM product_barcodes WHERE product_id = ?")) {
            delete.setLong(1, productId);
            delete.executeUpdate();
        }
        String insertCode = "INSERT INTO bar_codes (code) VALUES (?) "
                + "ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id)";
        String findCodeId = "SELECT id FROM bar_codes WHERE code = ?";
        String insertRelation = "INSERT INTO product_barcodes (product_id, bar_code_id) VALUES (?, ?)";
        for (BarCode barCode : barCodes) {
            try (PreparedStatement statement = connection.prepareStatement(insertCode)) {
                statement.setString(1, barCode.getCode());
                statement.executeUpdate();
            }
            long barCodeId;
            try (PreparedStatement statement = connection.prepareStatement(findCodeId)) {
                statement.setString(1, barCode.getCode());
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("No se pudo recuperar el código de barras.");
                    }
                    barCodeId = result.getLong(1);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(insertRelation)) {
                statement.setLong(1, productId);
                statement.setLong(2, barCodeId);
                statement.executeUpdate();
            }
        }
    }

    private void loadBarCodes(Connection connection, List<Product> products) throws SQLException {
        if (products.isEmpty()) {
            return;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < products.size(); i++) {
            if (i > 0) {
                placeholders.append(',');
            }
            placeholders.append('?');
        }
        String sql = "SELECT pb.product_id, bc.id, bc.code, bc.created_at "
                + "FROM product_barcodes pb JOIN bar_codes bc ON bc.id = pb.bar_code_id "
                + "WHERE pb.product_id IN (" + placeholders + ") ORDER BY bc.code";
        Map<Long, Product> byId = new HashMap<>();
        for (Product product : products) {
            byId.put(product.getId(), product);
        }
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < products.size(); i++) {
                statement.setLong(i + 1, products.get(i).getId());
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Product product = byId.get(result.getLong("product_id"));
                    product.getBarCodes().add(new BarCode(result.getLong("id"), result.getString("code"),
                            result.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        }
    }

    private Product mapProduct(ResultSet result) throws SQLException {
        Product product = new Product(
                result.getLong("id"),
                result.getInt("category_id"),
                result.getString("category_name"),
                result.getInt("tax_rate_id"),
                result.getString("tax_rate_name"),
                result.getBigDecimal("tax_rate"),
                result.getLong("supplier_id"),
                result.getString("supplier_name"),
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
        product.setSupplier(new Supplier(
                result.getLong("supplier_id"),
                result.getString("supplier_name"),
                result.getString("supplier_tax_id"),
                result.getString("supplier_email"),
                result.getString("supplier_phone"),
                result.getString("supplier_address"),
                result.getBoolean("supplier_active"),
                result.getTimestamp("supplier_created_at").toLocalDateTime(),
                result.getTimestamp("supplier_updated_at").toLocalDateTime()
        ));
        return product;
    }
}
