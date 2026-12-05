package persistence.dao;

import models.Category;
import persistence.commons.GenericDao;

import java.util.List;

public interface CategoryDao extends GenericDao<Category> {
    Category findById(int id);
    List<Category> findPage(String search, int offset, int limit);
    int countFiltered(String search);
    boolean nameExists(String name, int excludingId);
    List<Category> findActive();
}
