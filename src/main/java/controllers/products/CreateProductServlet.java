package controllers.products;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.BarCode;
import models.Category;
import models.Product;
import models.Supplier;
import models.TaxRate;
import services.ProductService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
            if (product == null || product.isNull()) {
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
            Product existingProduct = editing ? productService.findProductById(id) : null;
            if (editing && (id < 1 || existingProduct == null || existingProduct.isNull())) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El producto no existe.");
                return;
            }
            long currentSupplierId = existingProduct == null ? 0 : existingProduct.getSupplierId();
            long supplierId = Long.parseLong(req.getParameter("supplierId"));
            int categoryId = Integer.parseInt(req.getParameter("categoryId"));
            int taxRateId = Integer.parseInt(req.getParameter("taxRateId"));
            String code = trim(req.getParameter("code"));
            String name = trim(req.getParameter("name"));
            String description = trim(req.getParameter("description"));
            List<String> barCodeValues = parseBarCodes(req.getParameterValues("barCodes"));
            BigDecimal salePriceNet = new BigDecimal(req.getParameter("salePriceNet"));
            BigDecimal minStock = new BigDecimal(req.getParameter("minStock"));
            boolean active = !editing || "true".equals(req.getParameter("active"));
            boolean validCategory = productService.findActiveCategories().stream()
                    .anyMatch(category -> category.getId() == categoryId);
            boolean validTaxRate = productService.findActiveTaxRates().stream()
                    .anyMatch(taxRate -> taxRate.getId() == taxRateId);
            List<Supplier> suppliers = productService.findSuppliersForProduct(
                    editing ? currentSupplierId : null
            );
            Supplier supplier = suppliers.stream()
                    .filter(item -> item.getId() == supplierId)
                    .findFirst()
                    .orElse(null);
            if (code.isEmpty() || code.length() > 50 || name.isEmpty() || name.length() > 150
                    || description.length() > 255 || (editing && id < 1)
                    || supplier == null || barCodeValues.isEmpty()
                    || barCodeValues.stream().anyMatch(value -> value.length() > 64)
                    || salePriceNet.signum() < 0 || minStock.signum() < 0
                    || salePriceNet.scale() > 2 || salePriceNet.precision() > 15
                    || minStock.scale() > 3 || minStock.precision() > 15
                    || !validCategory || !validTaxRate) {
                throw new IllegalArgumentException();
            }
            product = new Product(id, categoryId, null, taxRateId, null, null, code, name,
                    description.isEmpty() ? null : description, salePriceNet, minStock, null, active);
            product.setSupplier(supplier);
            List<BarCode> barCodes = new ArrayList<>();
            for (String barCode : barCodeValues) {
                if (productService.barCodeExistsForOtherProduct(barCode, id)) {
                    req.setAttribute("formError", "El código de barras " + barCode + " ya está asignado a otro producto.");
                    req.setAttribute("formBarCodeValues", barCodeValues);
                    req.setAttribute("formSupplierId", supplierId);
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    showForm(req, resp, product, editing);
                    return;
                }
                barCodes.add(new BarCode(0, barCode, null));
            }
            product.setBarCodes(barCodes);
            if (productService.productCodeExists(code, id)) {
                req.setAttribute("formError", "Ya existe un producto con ese código.");
                req.setAttribute("formBarCodeValues", barCodeValues);
                req.setAttribute("formSupplierId", supplierId);
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                showForm(req, resp, product, editing);
                return;
            }
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("formError", "Revisa los datos: selecciona un proveedor, una categoría y un impuesto; ingresa al menos un código de barras válido y completa los campos obligatorios.");
            showForm(req, resp, readFormProduct(req, editing), editing);
            return;
        }

        if (editing) {
            int updated = productService.updateProduct(product);
            Product savedProduct = updated == 0 ? productService.findProductById(product.getId()) : null;
            if (updated == 0 && (savedProduct == null || savedProduct.isNull())) {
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
        req.setAttribute("suppliers", productService.findSuppliersForProduct(
                product == null ? null : product.getSupplierId()
        ));
        if (req.getAttribute("formBarCodeValues") == null) {
            List<String> values = product == null ? List.of() : product.getBarCodes().stream()
                    .map(BarCode::getCode).toList();
            req.setAttribute("formBarCodeValues", values.isEmpty() ? List.of("") : values);
        }
        req.setAttribute("pageTitle", editing ? "Editar producto" : "Nuevo producto");
        req.setAttribute("contentPage", "/WEB-INF/views/products/createProduct.jsp");
        req.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(req, resp);
    }

    private Product readFormProduct(HttpServletRequest req, boolean editing) {
        long id = 0;
        int categoryId = 0;
        int taxRateId = 0;
        long supplierId = 0;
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
            supplierId = Long.parseLong(req.getParameter("supplierId"));
        } catch (NumberFormatException ignored) {
            supplierId = 0;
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
        req.setAttribute("formSupplierId", req.getParameter("supplierId"));
        List<String> formBarCodes = parseSubmittedBarCodes(req.getParameterValues("barCodes"));
        req.setAttribute("formBarCodeValues", formBarCodes.isEmpty() ? List.of("") : formBarCodes);
        Product product = new Product(id, categoryId, null, taxRateId, null, null, trim(req.getParameter("code")),
                trim(req.getParameter("name")), trim(req.getParameter("description")), price,
                minStock, null, !editing || "true".equals(req.getParameter("active")));
        product.setSupplierId(supplierId);
        product.setBarCodes(formBarCodes.stream()
                .map(code -> new BarCode(0, code, null)).toList());
        return product;
    }

    private List<String> parseBarCodes(String[] submittedValues) {
        Set<String> uniqueCodes = new LinkedHashSet<>();
        for (String value : submittedValues == null ? new String[0] : submittedValues) {
            for (String line : value.split("\\R")) {
                String code = line.trim();
                if (!code.isEmpty() && !uniqueCodes.add(code)) {
                    throw new IllegalArgumentException("Hay códigos de barras duplicados.");
                }
            }
        }
        return new ArrayList<>(uniqueCodes);
    }

    private List<String> parseSubmittedBarCodes(String[] submittedValues) {
        Set<String> uniqueCodes = new LinkedHashSet<>();
        if (submittedValues != null) {
            for (String value : submittedValues) {
                if (value != null && !value.isBlank()) {
                    uniqueCodes.add(value.trim());
                }
            }
        }
        return new ArrayList<>(uniqueCodes);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
