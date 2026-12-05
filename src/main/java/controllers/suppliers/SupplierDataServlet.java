package controllers.suppliers;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Supplier;
import services.SupplierService;

import java.io.IOException;
import java.util.List;

@WebServlet("/suppliers/data")
public class SupplierDataServlet extends HttpServlet {
    private static final int PAGE_SIZE = 10;
    private SupplierService supplierService;

    @Override
    public void init() {
        supplierService = new SupplierService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
            int page = parsePage(request.getParameter("page"));
            String search = trimToNull(request.getParameter("search"));
            int totalItems = supplierService.count(search);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            page = Math.min(page, totalPages);
            List<Supplier> suppliers = supplierService.findPage(search, (page - 1) * PAGE_SIZE, PAGE_SIZE);

            StringBuilder json = new StringBuilder("{\"items\":[");
            for (int i = 0; i < suppliers.size(); i++) {
                Supplier supplier = suppliers.get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"id\":").append(supplier.getId())
                        .append(",\"businessName\":\"").append(escapeJson(supplier.getBusinessName())).append('"')
                        .append(",\"taxId\":");
                appendJsonString(json, supplier.getTaxId());
                json.append(",\"email\":");
                appendJsonString(json, supplier.getEmail());
                json.append(",\"phone\":");
                appendJsonString(json, supplier.getPhone());
                json.append(",\"address\":");
                appendJsonString(json, supplier.getAddress());
                json.append(",\"active\":").append(supplier.isActive())
                        .append(",\"createdAt\":\"").append(supplier.getCreatedAt()).append("\"}");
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

    private void appendJsonString(StringBuilder json, String value) {
        if (value == null) {
            json.append("null");
        } else {
            json.append('"').append(escapeJson(value)).append('"');
        }
    }

    private String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"': escaped.append("\\\""); break;
                case '\\': escaped.append("\\\\"); break;
                case '\b': escaped.append("\\b"); break;
                case '\f': escaped.append("\\f"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (character < 0x20) escaped.append(String.format("\\u%04x", (int) character));
                    else escaped.append(character);
            }
        }
        return escaped.toString();
    }
}
