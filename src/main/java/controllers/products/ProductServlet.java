package controllers.products;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Product;
import services.ProductService;

import java.io.IOException;
import java.util.ArrayList;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private ProductService productService;

    @Override
    public void init() throws ServletException {
        super.init();
        productService = new ProductService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        //ArrayList<Product> products = (ArrayList<Product>) productService.findAllProducts();

        req.setAttribute("pageTitle", "Productos");
        req.setAttribute("isAdmin", "admin".equalsIgnoreCase((String) req.getSession().getAttribute("role")));
        req.setAttribute("contentPage", "/WEB-INF/views/products/products.jsp");
        //req.setAttribute("products", products);
        req.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            int deleted = productService.deleteProduct(id);
            if (deleted == 0) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El producto no existe.");
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del producto no es válido.");
        }
    }
}
