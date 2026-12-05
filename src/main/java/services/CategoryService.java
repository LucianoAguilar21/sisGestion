package services;

import models.Category;
import models.nullObjects.NullCategory;
import persistence.commons.DaoFactory;

import java.util.List;

public class CategoryService {
    public Category findById(int id) {
        return DaoFactory.getCategoryDao().findById(id);
    }

    public List<Category> findAll() {
        return DaoFactory.getCategoryDao().findAll();
    }

    public List<Category> findActive() {
        return DaoFactory.getCategoryDao().findActive();
    }

    public List<Category> findPage(String search, int offset, int limit) {
        return DaoFactory.getCategoryDao().findPage(search, offset, limit);
    }

    public int count(String search) {
        return DaoFactory.getCategoryDao().countFiltered(search);
    }

    public boolean nameExists(String name, int excludingId) {
        return DaoFactory.getCategoryDao().nameExists(name, excludingId);
    }

    public int create(Category category) {
        return DaoFactory.getCategoryDao().insert(category);
    }

    public int update(Category category) {
        return DaoFactory.getCategoryDao().update(category);
    }

    public int deactivate(int id) {
        Category category = findById(id);
        return category instanceof NullCategory ? 0 : DaoFactory.getCategoryDao().delete(category);
    }
}
