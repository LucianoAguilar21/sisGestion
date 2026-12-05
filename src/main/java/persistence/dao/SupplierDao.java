package persistence.dao;

import models.Supplier;
import persistence.commons.GenericDao;

import java.util.List;

public interface SupplierDao extends GenericDao<Supplier> {
    Supplier findById(long id);
    List<Supplier> findPage(String search, int offset, int limit);
    int countFiltered(String search);
    boolean taxIdExists(String taxId, long excludingId);
}
