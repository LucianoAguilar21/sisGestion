<section class="product-form-page">
    <a class="product-back-link" href="${pageContext.request.contextPath}/products">&larr; Volver a productos</a>
    <h1>${isEditing ? 'Editar producto' : 'Nuevo producto'}</h1>
    <p>Completa la información del producto para guardarlo en el inventario.</p>

    <c:if test="${not empty formError}">
        <div class="alert alert-danger" role="alert"><c:out value="${formError}"/></div>
    </c:if>

    <form class="product-form" method="post"
          action="${pageContext.request.contextPath}${isEditing ? '/products/edit' : '/products/create'}">
        <c:if test="${isEditing}">
            <input type="hidden" name="id" value="${product.id}">
        </c:if>
        <label>
            Nombre
            <input type="text" name="name" maxlength="160" required
                   value="<c:out value='${formName != null ? formName : product.name}'/>">
        </label>
        <label>
            Código de barras
            <input type="text" name="barcode" maxlength="64"
                   value="<c:out value='${formBarcode != null ? formBarcode : product.barcode}'/>">
        </label>
        <div class="product-form-row">
            <label>
                Precio
                <input type="number" name="price" min="0" step="0.01" required
                       value="<c:out value='${formPrice != null ? formPrice : product.price}'/>">
            </label>
            <label>
                Stock
                <input type="number" name="stock" min="0" step="1" required
                       value="<c:out value='${formStock != null ? formStock : product.stock}'/>">
            </label>
        </div>
        <div class="product-form-actions">
            <a class="product-button product-button-plain" href="${pageContext.request.contextPath}/products">Cancelar</a>
            <button class="product-button product-button-primary" type="submit">
                ${isEditing ? 'Guardar cambios' : 'Crear producto'}
            </button>
        </div>
    </form>
</section>
