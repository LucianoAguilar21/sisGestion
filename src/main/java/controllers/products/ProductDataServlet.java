package controllers.products;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Product;
import services.ProductService;

import java.io.IOException;
import java.math.BigDecimal;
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
            Long id = parseOptionalLong(req.getParameter("id"));
            String name = trimToNull(req.getParameter("name"));
            String code = trimToNull(req.getParameter("code"));
            int totalItems = productService.countProducts(name, code, id);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
            page = Math.min(page, totalPages);
            List<Product> products = productService.findProducts(
                    name, code, id, (page - 1) * PAGE_SIZE, PAGE_SIZE
            );

            StringBuilder json = new StringBuilder("{\"items\":[");
            for (int i = 0; i < products.size(); i++) {
                Product product = products.get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"id\":").append(product.getId())
                        .append(",\"code\":\"").append(escapeJson(product.getCode())).append('"')
                        .append(",\"name\":\"").append(escapeJson(product.getName())).append('"')
                        .append(",\"category\":\"").append(escapeJson(product.getCategoryName())).append('"')
                        .append(",\"taxRateName\":\"").append(escapeJson(product.getTaxRateName())).append('"')
                        .append(",\"description\":");
                if (product.getDescription() == null) {
                    json.append("null");
                } else {
                    json.append('"').append(escapeJson(product.getDescription())).append('"');
                }
                json.append(",\"salePriceNet\":").append(decimal(product.getSalePriceNet()))
                        .append(",\"minStock\":").append(decimal(product.getMinStock()))
                        .append(",\"supplier\":\"").append(escapeJson(product.getSupplierName())).append('"')
                        .append(",\"barCodes\":[");
                for (int j = 0; j < product.getBarCodes().size(); j++) {
                    if (j > 0) {
                        json.append(',');
                    }
                    json.append('"').append(escapeJson(product.getBarCodes().get(j).getCode())).append('"');
                }
                json.append(']')
                        .append(",\"stock\":").append(decimal(product.getStock()))
                        .append(",\"active\":").append(product.isActive()).append('}');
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

    private Long parseOptionalLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        long parsed = Long.parseLong(value);
        if (parsed < 1) {
            throw new NumberFormatException();
        }
        return parsed;
    }

    private String decimal(BigDecimal value) {
        return value == null ? "0" : value.toPlainString();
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
