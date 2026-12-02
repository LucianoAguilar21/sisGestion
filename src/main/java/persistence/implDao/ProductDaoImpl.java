package persistence.implDao;

import models.Product;
import models.nullObjects.NullProduct;
import persistence.commons.ConnectionProvider;
import persistence.commons.MissingDataException;
import persistence.dao.ProductDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDaoImpl implements ProductDao {
    @Override
    public Product findbyID(Integer id) {
        String sql = "SELECT id, name, barcode, price, stock FROM products WHERE id = ?";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return mapProduct(rs);
                }
            }
            return NullProduct.build();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT id, name, barcode, price, stock FROM products ORDER BY id";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(mapProduct(rs));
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
    public List<Product> findPage(String name, String barcode, Integer id, int offset, int limit) {
        String sql = "SELECT id, name, barcode, price, stock FROM products"
                + " WHERE (? IS NULL OR name LIKE ?)"
                + " AND (? IS NULL OR barcode LIKE ?)"
                + " AND (? IS NULL OR id = ?)"
                + " ORDER BY id LIMIT ? OFFSET ?";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql)) {
            setFilters(st, name, barcode, id);
            st.setInt(7, limit);
            st.setInt(8, offset);
            try (ResultSet rs = st.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
                return products;
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int countFiltered(String name, String barcode, Integer id) {
        String sql = "SELECT COUNT(*) FROM products"
                + " WHERE (? IS NULL OR name LIKE ?)"
                + " AND (? IS NULL OR barcode LIKE ?)"
                + " AND (? IS NULL OR id = ?)";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql)) {
            setFilters(st, name, barcode, id);
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int insert(Product product) {
        String sql = "INSERT INTO products (name, barcode, price, stock) VALUES (?, ?, ?, ?)";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql)) {
            st.setString(1, product.getName());
            st.setString(2, product.getBarcode());
            st.setDouble(3, product.getPrice());
            st.setInt(4, product.getStock());
            return st.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int update(Product product) {
        String sql = "UPDATE products SET name = ?, barcode = ?, price = ?, stock = ? WHERE id = ?";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql)) {
            st.setString(1, product.getName());
            st.setString(2, product.getBarcode());
            st.setDouble(3, product.getPrice());
            st.setInt(4, product.getStock());
            st.setInt(5, product.getId());
            return st.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    @Override
    public int delete(Product product) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement st = ConnectionProvider.getConnection().prepareStatement(sql)) {
            st.setInt(1, product.getId());
            return st.executeUpdate();
        } catch (SQLException e) {
            throw new MissingDataException(e);
        }
    }

    private void setFilters(PreparedStatement st, String name, String barcode, Integer id) throws SQLException {
        if (name == null) {
            st.setNull(1, java.sql.Types.VARCHAR);
            st.setNull(2, java.sql.Types.VARCHAR);
        } else {
            st.setString(1, name);
            st.setString(2, "%" + name + "%");
        }
        if (barcode == null) {
            st.setNull(3, java.sql.Types.VARCHAR);
            st.setNull(4, java.sql.Types.VARCHAR);
        } else {
            st.setString(3, barcode);
            st.setString(4, "%" + barcode + "%");
        }
        if (id == null) {
            st.setNull(5, java.sql.Types.INTEGER);
            st.setNull(6, java.sql.Types.INTEGER);
        } else {
            st.setInt(5, id);
            st.setInt(6, id);
        }
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("barcode"),
                rs.getDouble("price"),
                rs.getInt("stock")
        );
    }
}
