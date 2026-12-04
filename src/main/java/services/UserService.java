package services;

import models.User;
import models.Role;
import models.nullObjects.NullUser;
import persistence.commons.DaoFactory;

import java.util.List;
import java.util.Locale;

public class UserService {

    public User findUserByEmail(String email) {
        return DaoFactory.getUserDao().findByEmail(email);
    }

    public User findUserById(long id) {
        return DaoFactory.getUserDao().findById(id);
    }

    public List<User> findAllUsers() {
        return DaoFactory.getUserDao().findAll();
    }

    public List<User> findUsers(String search, int offset, int limit) {
        return DaoFactory.getUserDao().findPage(search, offset, limit);
    }

    public int countUsers(String search) {
        return DaoFactory.getUserDao().countFiltered(search);
    }

    public List<Role> findRoles() {
        return DaoFactory.getUserDao().findRoles();
    }

    public User login(String email, String pass) {
        if (email == null || pass == null) {
            return NullUser.build();
        }

        String emailLower = email.trim().toLowerCase(Locale.ROOT);

        User usuario = DaoFactory.getUserDao()
                .findByEmail(emailLower);

        if (usuario == null || usuario.isNull()
                || !usuario.checkPassword(pass)) {

            return NullUser.build();
        }

        return usuario;

    }

    public boolean userExists(String email) {
        return DaoFactory.getUserDao().userExists(email);
    }

    public boolean emailExists(String email, long excludingId) {
        return DaoFactory.getUserDao().emailExists(email, excludingId);
    }

    public int createUser(User user, String password) {
        user.setPassword(password);
        return DaoFactory.getUserDao().insert(user);
    }

    public int updateUser(User user, String password) {
        if (password != null && !password.isBlank()) {
            user.setPassword(password);
        }
        return DaoFactory.getUserDao().update(user);
    }

    public int deactivateUser(long id) {
        User user = findUserById(id);
        return user.isNull() ? 0 : DaoFactory.getUserDao().delete(user);
    }

}
