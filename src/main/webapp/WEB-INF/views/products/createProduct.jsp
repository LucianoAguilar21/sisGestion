<section class="product-form-page">
    <a class="product-back-link" href="${pageContext.request.contextPath}/products">&larr; Volver a productos</a>
    <h1>${isEditing ? 'Editar producto' : 'Nuevo producto'}</h1>
    <p>Completa la información del producto del catálogo.</p>

    <c:if test="${not empty formError}">
        <div class="alert alert-danger" role="alert"><c:out value="${formError}"/></div>
    </c:if>
    <c:if test="${empty categories}">
        <div class="alert alert-danger" role="alert">
            No hay categorías activas. Crea una categoría antes de registrar productos.
        </div>
    </c:if>
    <c:if test="${empty suppliers}">
        <div class="alert alert-danger" role="alert">
            No hay proveedores activos. Crea un proveedor antes de registrar productos.
        </div>
    </c:if>

    <form class="product-form" method="post"
          action="${pageContext.request.contextPath}${isEditing ? '/products/edit' : '/products/create'}">
        <c:if test="${isEditing}">
            <input type="hidden" name="id" value="${product.id}">
        </c:if>
        <div class="product-form-row">
            <label>
                Código interno
                <input type="text" name="code" maxlength="50" required
                       value="<c:out value='${formCode != null ? formCode : product.code}'/>">
            </label>
            <label>
                Nombre
                <input type="text" name="name" maxlength="150" required
                       value="<c:out value='${formName != null ? formName : product.name}'/>">
            </label>
        </div>
        <label>
            Descripción
            <textarea name="description" maxlength="255" rows="3"><c:out value="${formDescription != null ? formDescription : product.description}"/></textarea>
        </label>
        <div class="product-form-row">
            <label>
                Proveedor
                <select name="supplierId" required>
                    <option value="">Selecciona un proveedor</option>
                    <c:forEach var="supplier" items="${suppliers}">
                        <option value="${supplier.id}"
                                ${formSupplierId == supplier.id || (formSupplierId == null && product.supplierId == supplier.id) ? 'selected' : ''}>
                            <c:out value="${supplier.businessName}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Categoría
                <select name="categoryId" required>
                    <option value="">Selecciona una categoría</option>
                    <c:forEach var="category" items="${categories}">
                        <option value="${category.id}"
                                ${formCategoryId == category.id || (formCategoryId == null && product.categoryId == category.id) ? 'selected' : ''}>
                            <c:out value="${category.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label>
                Impuesto
                <select name="taxRateId" required>
                    <option value="">Selecciona un impuesto</option>
                    <c:forEach var="taxRate" items="${taxRates}">
                        <option value="${taxRate.id}"
                                ${formTaxRateId == taxRate.id || (formTaxRateId == null && product.taxRateId == taxRate.id) ? 'selected' : ''}>
                            <c:out value="${taxRate.name}"/> (<c:out value="${taxRate.rate}"/>%)
                        </option>
                    </c:forEach>
                </select>
            </label>
        </div>
        <fieldset class="product-barcode-fields">
            <legend>Códigos de barras</legend>
            <p>Asocia uno o varios códigos de barras a este producto.</p>
            <div id="product-barcode-list" class="product-barcode-list">
                <c:forEach var="barCode" items="${formBarCodeValues}">
                    <div class="product-barcode-row">
                        <input type="text" name="barCodes" maxlength="64" required
                               aria-label="Código de barras"
                               value="<c:out value='${barCode}'/>"
                               placeholder="Ingresa un código de barras">
                        <button class="product-button product-button-plain product-barcode-remove"
                                type="button" aria-label="Quitar código de barras">Quitar</button>
                    </div>
                </c:forEach>
            </div>
            <button class="product-button product-button-secondary" id="product-barcode-add" type="button">
                Agregar código de barras
            </button>
        </fieldset>
        <div class="product-form-row">
            <label>
                Precio neto
                <input type="number" name="salePriceNet" min="0" step="0.01" required
                       value="<c:out value='${formSalePriceNet != null ? formSalePriceNet : product.salePriceNet}'/>">
            </label>
            <label>
                Stock mínimo
                <input type="number" name="minStock" min="0" step="0.001" required
                       value="<c:out value='${formMinStock != null ? formMinStock : product.minStock}'/>">
            </label>
        </div>
        <c:if test="${isEditing}">
            <label class="product-checkbox">
                <input type="checkbox" name="active" value="true" ${product.active ? 'checked' : ''}>
                Producto activo
            </label>
        </c:if>
        <div class="product-form-actions">
            <a class="product-button product-button-plain" href="${pageContext.request.contextPath}/products">Cancelar</a>
            <button class="product-button product-button-primary" type="submit" ${empty categories || empty taxRates || empty suppliers ? 'disabled' : ''}>
                ${isEditing ? 'Guardar cambios' : 'Crear producto'}
            </button>
        </div>
    </form>
</section>

<script>
(() => {
    const list = document.getElementById("product-barcode-list");
    const addButton = document.getElementById("product-barcode-add");

    function addBarcode(value = "") {
        const row = document.createElement("div");
        row.className = "product-barcode-row";

        const input = document.createElement("input");
        input.type = "text";
        input.name = "barCodes";
        input.maxLength = 64;
        input.required = true;
        input.setAttribute("aria-label", "Código de barras");
        input.placeholder = "Ingresa un código de barras";
        input.value = value;

        const removeButton = document.createElement("button");
        removeButton.className = "product-button product-button-plain product-barcode-remove";
        removeButton.type = "button";
        removeButton.textContent = "Quitar";
        removeButton.setAttribute("aria-label", "Quitar código de barras");
        removeButton.addEventListener("click", () => {
            if (list.children.length === 1) {
                input.value = "";
                input.focus();
            } else {
                row.remove();
            }
        });

        row.append(input, removeButton);
        list.appendChild(row);
    }

    list.querySelectorAll(".product-barcode-remove").forEach((button) => {
        button.addEventListener("click", () => {
            const row = button.closest(".product-barcode-row");
            if (list.children.length === 1) {
                row.querySelector("input").value = "";
                row.querySelector("input").focus();
            } else {
                row.remove();
            }
        });
    });

    addButton.addEventListener("click", () => addBarcode());
})();
</script>
