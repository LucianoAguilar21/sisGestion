package controllers.products;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Product;
import services.ProductService;

import java.io.IOException;
import java.util.List;

@WebServlet("/products/data")
public class ProductDataServlet extends HttpServlet {

    private static final int PAGE_SIZE = 10;
    private ProductService productService;

    @Override
    public void init() {
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            int page = parsePositiveInt(req.getParameter("page"), 1);
            Integer id = parseOptionalInt(req.getParameter("id"));
            String name = trimToNull(req.getParameter("name"));
            String barcode = trimToNull(req.getParameter("barcode"));
            int totalItems = productService.countProducts(name, barcode, id);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            page = Math.min(page, totalPages);
            List<Product> products = productService.findProducts(
                    name, barcode, id, (page - 1) * PAGE_SIZE, PAGE_SIZE
            );

            StringBuilder json = new StringBuilder("{\"items\":[");
            for (int i = 0; i < products.size(); i++) {
                Product product = products.get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"id\":").append(product.getId())
                        .append(",\"name\":\"").append(escapeJson(product.getName())).append('"')
                        .append(",\"barcode\":");
                if (product.getBarcode() == null) {
                    json.append("null");
                } else {
                    json.append('"').append(escapeJson(product.getBarcode())).append('"');
                }
                json.append(",\"price\":").append(product.getPrice())
                        .append(",\"stock\":").append(product.getStock()).append('}');
            }
            json.append("],\"page\":").append(page)
                    .append(",\"totalPages\":").append(totalPages)
                    .append(",\"totalItems\":").append(totalItems).append('}');
            resp.getWriter().write(json.toString());
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Los filtros numéricos no son válidos.");
        }
    }

    private int parsePositiveInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        int parsed = Integer.parseInt(value);
        if (parsed < 1) {
            throw new NumberFormatException();
        }
        return parsed;
    }

    private Integer parseOptionalInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        int parsed = Integer.parseInt(value);
        if (parsed < 1) {
            throw new NumberFormatException();
        }
        return parsed;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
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
