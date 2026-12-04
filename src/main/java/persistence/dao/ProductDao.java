package persistence.dao;

import models.Product;
import models.Category;
import models.TaxRate;
import persistence.commons.GenericDao;

import java.util.List;

public interface ProductDao extends GenericDao<Product> {
    Product findById(long id);
    List<Product> findPage(String name, String code, Long id, int offset, int limit);
    int countFiltered(String name, String code, Long id);
    boolean codeExists(String code, long excludingId);
    List<Category> findActiveCategories();
    List<TaxRate> findActiveTaxRates();
}
