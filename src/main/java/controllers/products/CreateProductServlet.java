package controllers.products;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Product;
import services.ProductService;

import java.io.IOException;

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
                product = productService.findProductById(Integer.parseInt(req.getParameter("id")));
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
        Product product;
        try {
            int id = editing ? Integer.parseInt(req.getParameter("id")) : 0;
            String name = trim(req.getParameter("name"));
            String barcode = trim(req.getParameter("barcode"));
            double price = Double.parseDouble(req.getParameter("price"));
            int stock = Integer.parseInt(req.getParameter("stock"));
            if (name.isEmpty() || name.length() > 160 || barcode.length() > 64
                    || (editing && id < 1) || price < 0 || !Double.isFinite(price) || stock < 0) {
                throw new IllegalArgumentException();
            }
            product = new Product(id, name, barcode.isEmpty() ? null : barcode, price, stock);
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("formError", "Revisa los datos ingresados. El nombre y el código deben respetar su longitud máxima; precio y stock deben ser valores válidos no negativos.");
            showForm(req, resp, readFormProduct(req), editing);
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
        req.setAttribute("pageTitle", editing ? "Editar producto" : "Nuevo producto");
        req.setAttribute("contentPage", "/WEB-INF/views/products/createProduct.jsp");
        req.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(req, resp);
    }

    private Product readFormProduct(HttpServletRequest req) {
        int id = 0;
        double price = 0;
        int stock = 0;
        try {
            id = Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException ignored) {
            // An invalid id will be rejected when the form is submitted again.
        }
        try {
            price = Double.parseDouble(req.getParameter("price"));
        } catch (NumberFormatException ignored) {
            // Keep the submitted values separately so the form can display them.
        }
        try {
            stock = Integer.parseInt(req.getParameter("stock"));
        } catch (NumberFormatException ignored) {
            // Keep the submitted values separately so the form can display them.
        }
        req.setAttribute("formName", req.getParameter("name"));
        req.setAttribute("formBarcode", req.getParameter("barcode"));
        req.setAttribute("formPrice", req.getParameter("price"));
        req.setAttribute("formStock", req.getParameter("stock"));
        return new Product(id, trim(req.getParameter("name")), trim(req.getParameter("barcode")), price, stock);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
