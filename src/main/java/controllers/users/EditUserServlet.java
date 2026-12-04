package controllers.users;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Role;
import models.User;
import services.UserService;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/users/create", "/users/edit"})
public class EditUserServlet extends HttpServlet {
    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean editing = request.getServletPath().endsWith("/edit");
        User user = null;
        if (editing) {
            try {
                user = userService.findUserById(Long.parseLong(request.getParameter("id")));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del usuario no es válido.");
                return;
            }
            if (user.isNull()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "El usuario no existe.");
                return;
            }
        }
        showForm(request, response, user, editing);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        boolean editing = request.getServletPath().endsWith("/edit");
        try {
            long id = editing ? Long.parseLong(request.getParameter("id")) : 0;
            String name = trim(request.getParameter("name"));
            String email = trim(request.getParameter("email")).toLowerCase(java.util.Locale.ROOT);
            String password = request.getParameter("password");
            String roleName = trim(request.getParameter("role"));
            boolean active = !editing || "true".equals(request.getParameter("active"));
            if (name.isEmpty() || name.length() > 100 || !isValidEmail(email)
                    || email.length() > 150 || (editing && id < 1)
                    || (!editing && (password == null || password.length() < 8))
                    || (password != null && !password.isEmpty() && password.length() < 8)
                    || !isValidRole(roleName)) {
                throw new IllegalArgumentException();
            }

            if (userService.emailExists(email, id)) {
                request.setAttribute("formError", "Ya existe un usuario registrado con ese correo electrónico.");
                request.setAttribute("formName", name);
                request.setAttribute("formEmail", email);
                request.setAttribute("formRole", roleName);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                showForm(request, response, formUser(id, name, email, roleName, active), editing);
                return;
            }

            User user = formUser(id, name, email, roleName, active);
            if (editing) {
                int updated = userService.updateUser(user, password);
                if (updated == 0 && userService.findUserById(id).isNull()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "El usuario no existe.");
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/users?updated=1");
            } else {
                userService.createUser(user, password);
                response.sendRedirect(request.getContextPath() + "/users?created=1");
            }
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("formError",
                    "Revisa los datos: nombre y correo son obligatorios; el correo debe ser válido y la contraseña nueva debe tener al menos 8 caracteres.");
            request.setAttribute("formName", request.getParameter("name"));
            request.setAttribute("formEmail", request.getParameter("email"));
            request.setAttribute("formRole", request.getParameter("role"));
            request.setAttribute("formId", request.getParameter("id"));
            request.setAttribute("formActive", "true".equals(request.getParameter("active")));
            User existingUser = null;
            if (editing) {
                try {
                    existingUser = userService.findUserById(Long.parseLong(request.getParameter("id")));
                } catch (NumberFormatException ignored) {
                    existingUser = null;
                }
            }
            showForm(request, response, existingUser, editing);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, User user, boolean editing)
            throws ServletException, IOException {
        List<Role> roles = userService.findRoles();
        request.setAttribute("userRecord", user);
        request.setAttribute("roles", roles);
        request.setAttribute("isEditing", editing);
        request.setAttribute("pageTitle", editing ? "Editar usuario" : "Nuevo usuario");
        request.setAttribute("contentPage", "/WEB-INF/views/users/createUser.jsp");
        request.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(request, response);
    }

    private User formUser(long id, String name, String email, String roleName, boolean active) {
        return new User(id, name, email, null, roleFor(roleName), active);
    }

    private boolean isValidRole(String name) {
        return userService.findRoles().stream().anyMatch(role -> role.getName().equalsIgnoreCase(name));
    }

    private Role roleFor(String name) {
        return userService.findRoles().stream()
                .filter(role -> role.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
