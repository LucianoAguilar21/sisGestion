<section class="products-page suppliers-page" data-context-path="${pageContext.request.contextPath}">
    <div class="products-heading">
        <div>
            <p class="products-eyebrow">Configuración</p>
            <h1>Proveedores</h1>
            <p>Administra los datos de contacto de tus proveedores.</p>
        </div>
        <a class="product-button product-button-primary"
           href="${pageContext.request.contextPath}/suppliers/create">Nuevo proveedor</a>
    </div>

    <c:if test="${not empty param.created}">
        <div class="product-notice">Proveedor creado correctamente.</div>
    </c:if>
    <c:if test="${not empty param.updated}">
        <div class="product-notice">Proveedor actualizado correctamente.</div>
    </c:if>

    <form class="products-filters" id="supplier-filters">
        <label>Buscar proveedor
            <input type="search" name="search" placeholder="Razón social, CUIT, correo o teléfono">
        </label>
        <button class="product-button product-button-secondary" type="submit">Buscar</button>
        <button class="product-button product-button-plain" type="reset">Limpiar</button>
    </form>

    <div class="products-table-wrap">
        <table class="products-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Razón social</th>
                <th>CUIT/RUT</th>
                <th>Correo</th>
                <th>Teléfono</th>
                <th>Estado</th>
                <th>Acciones</th>
            </tr>
            </thead>
            <tbody id="suppliers-body">
            <tr><td colspan="7" class="products-state">Cargando proveedores...</td></tr>
            </tbody>
        </table>
    </div>

    <div class="products-table-footer">
        <span id="suppliers-count" aria-live="polite"></span>
        <nav class="products-pagination" aria-label="Paginación de proveedores">
            <button type="button" class="product-button product-button-plain" id="suppliers-previous">Anterior</button>
            <span id="suppliers-page"></span>
            <button type="button" class="product-button product-button-plain" id="suppliers-next">Siguiente</button>
        </nav>
    </div>
</section>

<script>
(() => {
    const root = document.querySelector(".suppliers-page");
    const contextPath = root.dataset.contextPath;
    const filters = document.getElementById("supplier-filters");
    const body = document.getElementById("suppliers-body");
    const count = document.getElementById("suppliers-count");
    const pageLabel = document.getElementById("suppliers-page");
    const previous = document.getElementById("suppliers-previous");
    const next = document.getElementById("suppliers-next");
    let page = 1;
    let totalPages = 1;
    let searchTimer;

    function showState(message) {
        body.replaceChildren();
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = 7;
        cell.className = "products-state";
        cell.textContent = message;
        row.appendChild(cell);
        body.appendChild(row);
    }

    function addCell(row, value) {
        const cell = document.createElement("td");
        cell.textContent = value == null || value === "" ? "—" : value;
        row.appendChild(cell);
    }

    function renderSuppliers(suppliers) {
        body.replaceChildren();
        if (suppliers.length === 0) {
            showState("No se encontraron proveedores.");
            return;
        }
        suppliers.forEach((supplier) => {
            const row = document.createElement("tr");
            addCell(row, supplier.id);
            addCell(row, supplier.businessName);
            addCell(row, supplier.taxId);
            addCell(row, supplier.email);
            addCell(row, supplier.phone);
            addCell(row, supplier.active ? "Activo" : "Inactivo");
            const actions = document.createElement("td");
            actions.className = "product-actions";
            const edit = document.createElement("a");
            edit.className = "product-button product-button-plain";
            edit.href = contextPath + "/suppliers/edit?id=" + encodeURIComponent(supplier.id);
            edit.textContent = supplier.active ? "Editar" : "Reactivar";
            actions.appendChild(edit);
            if (supplier.active) {
                const deactivate = document.createElement("button");
                deactivate.type = "button";
                deactivate.className = "product-button product-button-danger";
                deactivate.textContent = "Desactivar";
                deactivate.addEventListener("click", () => deactivateSupplier(supplier.id));
                actions.appendChild(deactivate);
            }
            row.appendChild(actions);
            body.appendChild(row);
        });
    }

    async function loadSuppliers() {
        showState("Cargando proveedores...");
        const query = new URLSearchParams(new FormData(filters));
        query.set("page", page);
        try {
            const response = await fetch(contextPath + "/suppliers/data?" + query.toString(), {
                headers: { "Accept": "application/json" }
            });
            if (!response.ok) throw new Error("No se pudieron cargar los proveedores.");
            const data = await response.json();
            page = data.page;
            totalPages = data.totalPages;
            renderSuppliers(data.items);
            count.textContent = data.totalItems
                + (data.totalItems === 1 ? " proveedor" : " proveedores");
            pageLabel.textContent = "Página " + page + " de " + totalPages;
            previous.disabled = page <= 1;
            next.disabled = page >= totalPages;
        } catch (error) {
            showState(error.message);
        }
    }

    async function deactivateSupplier(id) {
        if (!window.confirm("¿Quieres desactivar este proveedor? Las compras existentes conservarán la referencia.")) {
            return;
        }
        const response = await fetch(contextPath + "/suppliers", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: new URLSearchParams({ id })
        });
        if (!response.ok) {
            window.alert("No se pudo desactivar el proveedor.");
            return;
        }
        await loadSuppliers();
    }

    filters.addEventListener("submit", (event) => {
        event.preventDefault();
        page = 1;
        loadSuppliers();
    });
    filters.addEventListener("input", () => {
        window.clearTimeout(searchTimer);
        searchTimer = window.setTimeout(() => {
            page = 1;
            loadSuppliers();
        }, 300);
    });
    filters.addEventListener("reset", () => window.setTimeout(() => {
        page = 1;
        loadSuppliers();
    }, 0));
    previous.addEventListener("click", () => {
        if (page > 1) { page--; loadSuppliers(); }
    });
    next.addEventListener("click", () => {
        if (page < totalPages) { page++; loadSuppliers(); }
    });
    loadSuppliers();
})();
</script>
