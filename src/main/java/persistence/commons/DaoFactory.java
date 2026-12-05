package persistence.commons;

import persistence.dao.CategoryDao;
import persistence.dao.ProductDao;
import persistence.dao.SupplierDao;
import persistence.dao.UserDao;
import persistence.implDao.CategoryDaoImpl;
import persistence.implDao.ProductDaoImpl;
import persistence.implDao.SupplierDaoImpl;
import persistence.implDao.UserDaoImpl;

public class DaoFactory {

    public static CategoryDao getCategoryDao() {
        return new CategoryDaoImpl();
    }

    public static ProductDao getProductDao() {
        return new ProductDaoImpl();
    }

    public static SupplierDao getSupplierDao() {
        return new SupplierDaoImpl();
    }

    public static UserDao getUserDao() {
        return new UserDaoImpl();
    }

}
