<section class="product-form-page">
    <a class="product-back-link" href="${pageContext.request.contextPath}/users">&larr; Volver a usuarios</a>
    <h1>${isEditing ? 'Editar usuario' : 'Nuevo usuario'}</h1>
    <p>Configura los datos de acceso y el rol del usuario.</p>

    <c:if test="${not empty formError}">
        <div class="alert alert-danger" role="alert"><c:out value="${formError}"/></div>
    </c:if>
    <c:if test="${empty roles}">
        <div class="alert alert-danger" role="alert">No hay roles disponibles en la base de datos.</div>
    </c:if>

    <form class="product-form" method="post"
          action="${pageContext.request.contextPath}${isEditing ? '/users/edit' : '/users/create'}">
        <c:if test="${isEditing}">
            <input type="hidden" name="id" value="${formId != null ? formId : userRecord.id}">
        </c:if>
        <label>
            Nombre
            <input type="text" name="name" maxlength="100" required
                   value="<c:out value='${formName != null ? formName : userRecord.name}'/>">
        </label>
        <label>
            Correo electrónico
            <input type="email" name="email" maxlength="150" required
                   value="<c:out value='${formEmail != null ? formEmail : userRecord.email}'/>">
        </label>
        <label>
            Rol
            <select name="role" required>
                <option value="">Selecciona un rol</option>
                <c:forEach var="availableRole" items="${roles}">
                    <option value="<c:out value='${availableRole.name}'/>"
                            ${formRole == availableRole.name || (formRole == null && userRecord.role.name == availableRole.name) ? 'selected' : ''}>
                        <c:out value="${availableRole.name}"/>
                    </option>
                </c:forEach>
            </select>
        </label>
        <label>
            ${isEditing ? 'Nueva contraseña (opcional)' : 'Contraseña'}
            <input type="password" name="password" minlength="8"
                   ${isEditing ? '' : 'required'} autocomplete="new-password">
        </label>
        <c:if test="${isEditing}">
            <label class="product-checkbox">
                <input type="checkbox" name="active" value="true"
                       ${formActive != null ? (formActive ? 'checked' : '') : (userRecord.active ? 'checked' : '')}>
                Usuario activo
            </label>
        </c:if>
        <div class="product-form-actions">
            <a class="product-button product-button-plain" href="${pageContext.request.contextPath}/users">Cancelar</a>
            <button class="product-button product-button-primary" type="submit" ${empty roles ? 'disabled' : ''}>
                ${isEditing ? 'Guardar cambios' : 'Crear usuario'}
            </button>
        </div>
    </form>
</section>
