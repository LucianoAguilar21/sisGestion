package services;

import models.Supplier;
import models.nullObjects.NullSupplier;
import persistence.commons.DaoFactory;

import java.util.List;

public class SupplierService {
    public Supplier findById(long id) {
        return DaoFactory.getSupplierDao().findById(id);
    }

    public List<Supplier> findAll() {
        return DaoFactory.getSupplierDao().findAll();
    }

    public List<Supplier> findPage(String search, int offset, int limit) {
        return DaoFactory.getSupplierDao().findPage(search, offset, limit);
    }

    public int count(String search) {
        return DaoFactory.getSupplierDao().countFiltered(search);
    }

    public boolean taxIdExists(String taxId, long excludingId) {
        return DaoFactory.getSupplierDao().taxIdExists(taxId, excludingId);
    }

    public int create(Supplier supplier) {
        return DaoFactory.getSupplierDao().insert(supplier);
    }

    public int update(Supplier supplier) {
        return DaoFactory.getSupplierDao().update(supplier);
    }

    public int deactivate(long id) {
        Supplier supplier = findById(id);
        return supplier instanceof NullSupplier ? 0 : DaoFactory.getSupplierDao().delete(supplier);
    }
}
