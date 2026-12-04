package controllers.auth;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {
        "/products",
        "/products/*",
        "/users",
        "/users/*"
})
public class AuthorizationFilter implements Filter{

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("user") == null) {

            resp.sendRedirect(req.getContextPath());
            return;
        }

        String role = (String) session.getAttribute("role");
        boolean isAdmin = "admin".equalsIgnoreCase(role);
        boolean isReadOnlyRequest = "GET".equals(req.getMethod())
                || "HEAD".equals(req.getMethod())
                || "OPTIONS".equals(req.getMethod());
        String path = req.getServletPath();
        boolean isUserManagement = path.equals("/users") || path.startsWith("/users/");
        boolean isProductManagementPage = path.endsWith("/create")
                || path.endsWith("/edit")
                || path.endsWith("/configuracion");

        if (isUserManagement
                || (!isReadOnlyRequest && !isAdmin)
                || (isProductManagementPage && !isAdmin)) {
            resp.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Solo un administrador puede acceder a la administración."
            );
            return;
        }

        chain.doFilter(request, response);
    }

}
