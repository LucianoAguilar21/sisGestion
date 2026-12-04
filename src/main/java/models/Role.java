package models;

import java.util.Locale;

public class Role {
    public static final Role ADMIN = new Role(0, "ADMIN", "Administrador del sistema");
    public static final Role USER = new Role(0, "USER", "Usuario operativo");

    private final int id;
    private final String name;
    private final String description;

    public Role(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public static Role valueOf(String name) {
        if (name == null) {
            throw new IllegalArgumentException("El nombre del rol no puede ser nulo.");
        }
        String normalized = name.toUpperCase(Locale.ROOT);
        if ("ADMIN".equals(normalized)) {
            return ADMIN;
        }
        if ("USER".equals(normalized)) {
            return USER;
        }
        throw new IllegalArgumentException("Rol desconocido: " + name);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getRoleName() {
        return name.toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return name;
    }
}
