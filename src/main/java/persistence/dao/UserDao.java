package persistence.dao;

import models.User;
import models.Role;
import persistence.commons.GenericDao;

import java.util.List;

public interface UserDao extends GenericDao<User> {

    public User findByEmail(String email);

    public boolean userExists(String email);

    User findById(long id);
    List<User> findPage(String search, int offset, int limit);
    int countFiltered(String search);
    boolean emailExists(String email, long excludingId);
    List<Role> findRoles();
}
