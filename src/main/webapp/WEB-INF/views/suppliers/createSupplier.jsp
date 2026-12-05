<section class="product-form-page">
    <a class="product-back-link" href="${pageContext.request.contextPath}/suppliers">&larr; Volver a proveedores</a>
    <h1>${isEditing ? 'Editar proveedor' : 'Nuevo proveedor'}</h1>
    <p>Completa la información comercial y de contacto.</p>

    <c:if test="${not empty formError}">
        <div class="alert alert-danger" role="alert"><c:out value="${formError}"/></div>
    </c:if>

    <form class="product-form" method="post"
          action="${pageContext.request.contextPath}${isEditing ? '/suppliers/edit' : '/suppliers/create'}">
        <c:if test="${isEditing}">
            <input type="hidden" name="id" value="${formId != null ? formId : supplier.id}">
        </c:if>
        <label>
            Razón social
            <input type="text" name="businessName" maxlength="150" required
                   value="<c:out value='${formBusinessName != null ? formBusinessName : supplier.businessName}'/>">
        </label>
        <div class="product-form-row">
            <label>
                CUIT/RUT
                <input type="text" name="taxId" maxlength="20"
                       value="<c:out value='${formTaxId != null ? formTaxId : supplier.taxId}'/>">
            </label>
            <label>
                Correo electrónico
                <input type="email" name="email" maxlength="150"
                       value="<c:out value='${formEmail != null ? formEmail : supplier.email}'/>">
            </label>
        </div>
        <div class="product-form-row">
            <label>
                Teléfono
                <input type="tel" name="phone" maxlength="30"
                       value="<c:out value='${formPhone != null ? formPhone : supplier.phone}'/>">
            </label>
            <label>
                Dirección
                <input type="text" name="address" maxlength="255"
                       value="<c:out value='${formAddress != null ? formAddress : supplier.address}'/>">
            </label>
        </div>
        <c:if test="${isEditing}">
            <label class="product-checkbox">
                <input type="checkbox" name="active" value="true"
                       ${formActive != null ? (formActive ? 'checked' : '') : (supplier.active ? 'checked' : '')}>
                Proveedor activo
            </label>
        </c:if>
        <div class="product-form-actions">
            <a class="product-button product-button-plain" href="${pageContext.request.contextPath}/suppliers">Cancelar</a>
            <button class="product-button product-button-primary" type="submit">
                ${isEditing ? 'Guardar cambios' : 'Crear proveedor'}
            </button>
        </div>
    </form>
</section>
