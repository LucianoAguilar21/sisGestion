package persistence.dao;

import models.Product;
import persistence.commons.GenericDao;

import java.util.List;

public interface ProductDao extends GenericDao<Product> {
    List<Product> findPage(String name, String barcode, Integer id, int offset, int limit);
    int countFiltered(String name, String barcode, Integer id);
}
