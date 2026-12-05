package controllers.categories;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Category;
import services.CategoryService;

import java.io.IOException;
import java.util.List;

@WebServlet("/categories/data")
public class CategoryDataServlet extends HttpServlet {
    private static final int PAGE_SIZE = 10;
    private CategoryService categoryService;

    @Override
    public void init() {
        categoryService = new CategoryService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            int page = parsePage(request.getParameter("page"));
            String search = trimToNull(request.getParameter("search"));
            int totalItems = categoryService.count(search);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            page = Math.min(page, totalPages);
            List<Category> categories = categoryService.findPage(search, (page - 1) * PAGE_SIZE, PAGE_SIZE);

            StringBuilder json = new StringBuilder("{\"items\":[");
            for (int i = 0; i < categories.size(); i++) {
                Category category = categories.get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"id\":").append(category.getId())
                        .append(",\"name\":\"").append(escapeJson(category.getName())).append('"')
                        .append(",\"description\":");
                if (category.getDescription() == null) {
                    json.append("null");
                } else {
                    json.append('"').append(escapeJson(category.getDescription())).append('"');
                }
                json.append(",\"active\":").append(category.isActive()).append('}');
            }
            json.append("],\"page\":").append(page)
                    .append(",\"totalPages\":").append(totalPages)
                    .append(",\"totalItems\":").append(totalItems).append('}');
            response.getWriter().write(json.toString());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El número de página no es válido.");
        }
    }

    private int parsePage(String value) {
        if (value == null || value.isBlank()) {
            return 1;
        }
        int page = Integer.parseInt(value);
        if (page < 1) {
            throw new NumberFormatException();
        }
        return page;
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.toString();
    }
}
