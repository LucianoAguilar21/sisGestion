package controllers.categories;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Category;
import services.CategoryService;

import java.io.IOException;

@WebServlet(urlPatterns = {"/categories/create", "/categories/edit"})
public class EditCategoryServlet extends HttpServlet {
    private CategoryService categoryService;

    @Override
    public void init() {
        categoryService = new CategoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean editing = request.getServletPath().endsWith("/edit");
        Category category = null;
        if (editing) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                if (id < 1) {
                    throw new NumberFormatException();
                }
                category = categoryService.findById(id);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador de categoría no es válido.");
                return;
            }
            if (category.isNull()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "La categoría no existe.");
                return;
            }
        }
        showForm(request, response, category, editing);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        boolean editing = request.getServletPath().endsWith("/edit");
        try {
            int id = editing ? Integer.parseInt(request.getParameter("id")) : 0;
            String name = trim(request.getParameter("name"));
            String description = trim(request.getParameter("description"));
            boolean active = !editing || "true".equals(request.getParameter("active"));
            if (name.isEmpty() || name.length() > 100 || description.length() > 255 || (editing && id < 1)) {
                throw new IllegalArgumentException();
            }
            Category category = new Category(id, name, description.isEmpty() ? null : description, active, null);
            if (categoryService.nameExists(name, id)) {
                request.setAttribute("formError", "Ya existe una categoría con ese nombre.");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                showForm(request, response, category, editing);
                return;
            }
            if (editing) {
                int updated = categoryService.update(category);
                if (updated == 0 && categoryService.findById(id).isNull()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "La categoría no existe.");
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/categories?updated=1");
            } else {
                categoryService.create(category);
                response.sendRedirect(request.getContextPath() + "/categories?created=1");
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("formError", "El nombre es obligatorio (máximo 100 caracteres) y la descripción admite hasta 255 caracteres.");
            request.setAttribute("formName", request.getParameter("name"));
            request.setAttribute("formDescription", request.getParameter("description"));
            request.setAttribute("formId", request.getParameter("id"));
            request.setAttribute("formActive", "true".equals(request.getParameter("active")));
            Category existingCategory = null;
            if (editing) {
                try {
                    existingCategory = categoryService.findById(Integer.parseInt(request.getParameter("id")));
                } catch (NumberFormatException ignored) {
                    existingCategory = null;
                }
            }
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(request, response, existingCategory, editing);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Category category,
                          boolean editing) throws ServletException, IOException {
        request.setAttribute("category", category);
        request.setAttribute("isEditing", editing);
        request.setAttribute("pageTitle", editing ? "Editar categoría" : "Nueva categoría");
        request.setAttribute("contentPage", "/WEB-INF/views/categories/createCategory.jsp");
        request.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(request, response);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
