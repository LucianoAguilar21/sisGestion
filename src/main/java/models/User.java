package models;
import org.mindrot.jbcrypt.BCrypt;
import java.time.LocalDateTime;

public class User {

    private long id;
    private String name;
    private String email;
    private String passwordHash;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public User(long id, String name, String email, String passwordHash, Role role) {
        this(id, name, email, passwordHash, role, true);
    }

    public User(long id, String name, String email, String passwordHash, Role role, boolean active) {
        this(id, name, email, passwordHash, role, active, null, null);
    }

    public User(long id, String name, String email, String passwordHash, Role role, boolean active,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public boolean checkPassword(String password) {
        if (password == null || this.passwordHash == null) {
            return false;
        }

        return BCrypt.checkpw(password, this.passwordHash);
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPassword(String password) {
        this.passwordHash = BCrypt.hashpw(password,  BCrypt.gensalt(12));
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public boolean isNull() {
        return false;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role.getRoleName() + '\'' +
                ", active=" + active +
                '}';
    }
}
