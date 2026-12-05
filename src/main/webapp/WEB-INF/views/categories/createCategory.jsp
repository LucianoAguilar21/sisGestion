<section class="product-form-page">
    <a class="product-back-link" href="${pageContext.request.contextPath}/categories">&larr; Volver a categorías</a>
    <h1>${isEditing ? 'Editar categoría' : 'Nueva categoría'}</h1>
    <p>Define el nombre y la descripción de la categoría.</p>

    <c:if test="${not empty formError}">
        <div class="alert alert-danger" role="alert"><c:out value="${formError}"/></div>
    </c:if>

    <form class="product-form" method="post"
          action="${pageContext.request.contextPath}${isEditing ? '/categories/edit' : '/categories/create'}">
        <c:if test="${isEditing}">
            <input type="hidden" name="id" value="${formId != null ? formId : category.id}">
        </c:if>
        <label>
            Nombre
            <input type="text" name="name" maxlength="100" required
                   value="<c:out value='${formName != null ? formName : category.name}'/>">
        </label>
        <label>
            Descripción
            <textarea name="description" maxlength="255" rows="4"><c:out value="${formDescription != null ? formDescription : category.description}"/></textarea>
        </label>
        <c:if test="${isEditing}">
            <label class="product-checkbox">
                <input type="checkbox" name="active" value="true"
                       ${formActive != null ? (formActive ? 'checked' : '') : (category.active ? 'checked' : '')}>
                Categoría activa
            </label>
        </c:if>
        <div class="product-form-actions">
            <a class="product-button product-button-plain" href="${pageContext.request.contextPath}/categories">Cancelar</a>
            <button class="product-button product-button-primary" type="submit">
                ${isEditing ? 'Guardar cambios' : 'Crear categoría'}
            </button>
        </div>
    </form>
</section>
