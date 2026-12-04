package controllers.products;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Category;
import models.Product;
import models.TaxRate;
import services.ProductService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(urlPatterns = {"/products/create", "/products/edit"})
public class CreateProductServlet extends HttpServlet {

    private ProductService productService;

    @Override
    public void init() {
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean editing = req.getServletPath().endsWith("/edit");
        Product product = null;
        if (editing) {
            try {
                product = productService.findProductById(Long.parseLong(req.getParameter("id")));
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del producto no es válido.");
                return;
            }
            if (product.isNull()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El producto no existe.");
                return;
            }
        }

        showForm(req, resp, product, editing);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        boolean editing = req.getServletPath().endsWith("/edit");
        Product product = null;
        try {
            long id = editing ? Long.parseLong(req.getParameter("id")) : 0;
            int categoryId = Integer.parseInt(req.getParameter("categoryId"));
            int taxRateId = Integer.parseInt(req.getParameter("taxRateId"));
            String code = trim(req.getParameter("code"));
            String name = trim(req.getParameter("name"));
            String description = trim(req.getParameter("description"));
            BigDecimal salePriceNet = new BigDecimal(req.getParameter("salePriceNet"));
            BigDecimal minStock = new BigDecimal(req.getParameter("minStock"));
            boolean active = !editing || "true".equals(req.getParameter("active"));
            boolean validCategory = productService.findActiveCategories().stream()
                    .anyMatch(category -> category.getId() == categoryId);
            boolean validTaxRate = productService.findActiveTaxRates().stream()
                    .anyMatch(taxRate -> taxRate.getId() == taxRateId);
            if (code.isEmpty() || code.length() > 50 || name.isEmpty() || name.length() > 150
                    || description.length() > 255 || (editing && id < 1)
                    || salePriceNet.signum() < 0 || minStock.signum() < 0
                    || salePriceNet.scale() > 2 || salePriceNet.precision() > 15
                    || minStock.scale() > 3 || minStock.precision() > 15
                    || !validCategory || !validTaxRate) {
                throw new IllegalArgumentException();
            }
            product = new Product(id, categoryId, null, taxRateId, null, null, code, name,
                    description.isEmpty() ? null : description, salePriceNet, minStock, null, active);
            if (productService.productCodeExists(code, id)) {
                req.setAttribute("formError", "Ya existe un producto con ese código.");
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                showForm(req, resp, product, editing);
                return;
            }
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("formError", "Revisa los datos: código y nombre son obligatorios; selecciona una categoría y un impuesto, e ingresa valores no negativos con la precisión permitida.");
            showForm(req, resp, readFormProduct(req, editing), editing);
            return;
        }

        if (editing) {
            int updated = productService.updateProduct(product);
            if (updated == 0 && productService.findProductById(product.getId()).isNull()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El producto no existe.");
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/products?updated=1");
        } else {
            productService.createProduct(product);
            resp.sendRedirect(req.getContextPath() + "/products?created=1");
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Product product, boolean editing)
            throws ServletException, IOException {
        req.setAttribute("product", product);
        req.setAttribute("isEditing", editing);
        req.setAttribute("categories", productService.findActiveCategories());
        req.setAttribute("taxRates", productService.findActiveTaxRates());
        req.setAttribute("pageTitle", editing ? "Editar producto" : "Nuevo producto");
        req.setAttribute("contentPage", "/WEB-INF/views/products/createProduct.jsp");
        req.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(req, resp);
    }

    private Product readFormProduct(HttpServletRequest req, boolean editing) {
        long id = 0;
        int categoryId = 0;
        int taxRateId = 0;
        BigDecimal price = BigDecimal.ZERO;
        BigDecimal minStock = BigDecimal.ZERO;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException ignored) {
            id = 0;
        }
        try {
            categoryId = Integer.parseInt(req.getParameter("categoryId"));
        } catch (NumberFormatException ignored) {
            categoryId = 0;
        }
        try {
            taxRateId = Integer.parseInt(req.getParameter("taxRateId"));
        } catch (NumberFormatException ignored) {
            taxRateId = 0;
        }
        try {
            price = new BigDecimal(req.getParameter("salePriceNet"));
        } catch (NumberFormatException | NullPointerException ignored) {
            price = BigDecimal.ZERO;
        }
        try {
            minStock = new BigDecimal(req.getParameter("minStock"));
        } catch (NumberFormatException | NullPointerException ignored) {
            minStock = BigDecimal.ZERO;
        }
        req.setAttribute("formCode", req.getParameter("code"));
        req.setAttribute("formName", req.getParameter("name"));
        req.setAttribute("formDescription", req.getParameter("description"));
        req.setAttribute("formSalePriceNet", req.getParameter("salePriceNet"));
        req.setAttribute("formMinStock", req.getParameter("minStock"));
        req.setAttribute("formCategoryId", req.getParameter("categoryId"));
        req.setAttribute("formTaxRateId", req.getParameter("taxRateId"));
        return new Product(id, categoryId, null, taxRateId, null, null, trim(req.getParameter("code")),
                trim(req.getParameter("name")), trim(req.getParameter("description")), price,
                minStock, null, !editing || "true".equals(req.getParameter("active")));
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
