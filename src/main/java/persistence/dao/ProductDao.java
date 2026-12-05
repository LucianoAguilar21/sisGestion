package persistence.dao;

import models.Product;
import models.Category;
import models.TaxRate;
import models.Supplier;
import persistence.commons.GenericDao;

import java.util.List;

public interface ProductDao extends GenericDao<Product> {
    Product findById(long id);
    List<Product> findPage(String name, String code, Long id, int offset, int limit);
    int countFiltered(String name, String code, Long id);
    boolean codeExists(String code, long excludingId);
    boolean barCodeExistsForOtherProduct(String code, long excludingProductId);
    List<Category> findActiveCategories();
    List<TaxRate> findActiveTaxRates();
    List<Supplier> findSuppliersForProduct(Long selectedSupplierId);
}
