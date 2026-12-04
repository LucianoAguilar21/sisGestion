import models.Product;
import models.Role;
import models.User;
import org.mindrot.jbcrypt.BCrypt;
import persistence.commons.ConnectionProvider;
import persistence.commons.DaoFactory;
import persistence.dao.ProductDao;
import persistence.dao.UserDao;

public class App {

    public static void main(String[] args) {

        ProductDao productDao = DaoFactory.getProductDao();
        UserDao userDao = DaoFactory.getUserDao();

        Product p = productDao.findbyID(1);

        System.out.println(p);


        System.out.println("---------------------");

        System.out.println(productDao.findAll());

        System.out.println("---------------------");

        String hash = BCrypt.hashpw("password", BCrypt.gensalt(12));
        System.out.println(hash);
        User john = new User(0, "John Doe", "john.doe@example.com", null, Role.USER);
        john.setPassword("password");
        System.out.println(userDao.insert(john));
        User admin = new User(0, "Aguilar", "aguilar@example.com", null, Role.ADMIN);
        admin.setPassword("password");
        System.out.println(userDao.insert(admin));
        User user = new User(0, "User", "user@example.com", null, Role.USER);
        user.setPassword("password");
        System.out.println(userDao.insert(user));
        System.out.println(userDao.findByEmail("john.doe@example.com"));


    }

}
