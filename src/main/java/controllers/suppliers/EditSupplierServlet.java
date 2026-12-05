package controllers.suppliers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Supplier;
import services.SupplierService;

import java.io.IOException;
import java.util.Locale;

@WebServlet(urlPatterns = {"/suppliers/create", "/suppliers/edit"})
public class EditSupplierServlet extends HttpServlet {
    private SupplierService supplierService;

    @Override
    public void init() {
        supplierService = new SupplierService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean editing = request.getServletPath().endsWith("/edit");
        Supplier supplier = null;
        if (editing) {
            try {
                long id = Long.parseLong(request.getParameter("id"));
                if (id < 1) throw new NumberFormatException();
                supplier = supplierService.findById(id);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del proveedor no es válido.");
                return;
            }
            if (supplier.isNull()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "El proveedor no existe.");
                return;
            }
        }
        showForm(request, response, supplier, editing);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        boolean editing = request.getServletPath().endsWith("/edit");
        try {
            long id = editing ? Long.parseLong(request.getParameter("id")) : 0;
            String businessName = trim(request.getParameter("businessName"));
            String taxId = trim(request.getParameter("taxId"));
            String email = trim(request.getParameter("email")).toLowerCase(Locale.ROOT);
            String phone = trim(request.getParameter("phone"));
            String address = trim(request.getParameter("address"));
            boolean active = !editing || "true".equals(request.getParameter("active"));

            if (businessName.isEmpty() || businessName.length() > 150
                    || taxId.length() > 20 || email.length() > 150
                    || phone.length() > 30 || address.length() > 255
                    || (!email.isEmpty() && !isValidEmail(email))
                    || (editing && id < 1)) {
                throw new IllegalArgumentException();
            }

            if (!taxId.isEmpty() && supplierService.taxIdExists(taxId, id)) {
                request.setAttribute("formError", "Ya existe un proveedor con ese CUIT/RUT.");
                setFormValues(request, businessName, taxId, email, phone, address);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                showForm(request, response, formSupplier(id, businessName, taxId, email, phone, address, active), editing);
                return;
            }

            Supplier supplier = formSupplier(id, businessName, taxId, email, phone, address, active);
            if (editing) {
                int updated = supplierService.update(supplier);
                if (updated == 0 && supplierService.findById(id).isNull()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "El proveedor no existe.");
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/suppliers?updated=1");
            } else {
                supplierService.create(supplier);
                response.sendRedirect(request.getContextPath() + "/suppliers?created=1");
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("formError",
                    "Revisa los datos: la razón social es obligatoria y los campos deben respetar sus longitudes; el correo debe ser válido.");
            String businessName = trim(request.getParameter("businessName"));
            String taxId = trim(request.getParameter("taxId"));
            String email = trim(request.getParameter("email")).toLowerCase(Locale.ROOT);
            String phone = trim(request.getParameter("phone"));
            String address = trim(request.getParameter("address"));
            setFormValues(request, businessName, taxId, email, phone, address);
            long id = 0;
            Supplier existingSupplier = null;
            if (editing) {
                try {
                    id = Long.parseLong(request.getParameter("id"));
                    existingSupplier = supplierService.findById(id);
                } catch (NumberFormatException ignored) {
                    existingSupplier = null;
                }
            }
            request.setAttribute("formId", request.getParameter("id"));
            request.setAttribute("formActive", "true".equals(request.getParameter("active")));
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            showForm(request, response, existingSupplier == null
                    ? formSupplier(id, businessName, taxId, email, phone, address, !editing || "true".equals(request.getParameter("active")))
                    : existingSupplier, editing);
        }
    }

    private Supplier formSupplier(long id, String businessName, String taxId, String email,
                                  String phone, String address, boolean active) {
        return new Supplier(id, businessName, emptyToNull(taxId), emptyToNull(email),
                emptyToNull(phone), emptyToNull(address), active, null, null);
    }

    private void setFormValues(HttpServletRequest request, String businessName, String taxId,
                               String email, String phone, String address) {
        request.setAttribute("formBusinessName", businessName);
        request.setAttribute("formTaxId", taxId);
        request.setAttribute("formEmail", email);
        request.setAttribute("formPhone", phone);
        request.setAttribute("formAddress", address);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Supplier supplier,
                          boolean editing) throws ServletException, IOException {
        request.setAttribute("supplier", supplier);
        request.setAttribute("isEditing", editing);
        request.setAttribute("pageTitle", editing ? "Editar proveedor" : "Nuevo proveedor");
        request.setAttribute("contentPage", "/WEB-INF/views/suppliers/createSupplier.jsp");
        request.getRequestDispatcher("/WEB-INF/views/layouts/main.jsp").forward(request, response);
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
