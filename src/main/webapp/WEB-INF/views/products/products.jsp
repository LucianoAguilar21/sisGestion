<section class="products-page"
         data-context-path="${pageContext.request.contextPath}"
         data-admin="${isAdmin}">
    <div class="products-heading">
        <div>
            <p class="products-eyebrow">Inventario</p>
            <h1>Productos</h1>
            <p>Consulta el catálogo y el estado del inventario.</p>
        </div>
        <c:if test="${isAdmin}">
            <a class="product-button product-button-primary"
               href="${pageContext.request.contextPath}/products/create">Nuevo producto</a>
        </c:if>
    </div>

    <c:if test="${not empty param.created}">
        <div class="product-notice">Producto creado correctamente.</div>
    </c:if>
    <c:if test="${not empty param.updated}">
        <div class="product-notice">Producto actualizado correctamente.</div>
    </c:if>

    <form class="products-filters" id="product-filters">
        <label>Nombre
            <input type="search" name="name" placeholder="Buscar por nombre">
        </label>
        <label>Código interno o de barras
            <input type="search" name="code" placeholder="Buscar por código">
        </label>
        <label>ID
            <input type="number" name="id" min="1" placeholder="Buscar por ID">
        </label>
        <button class="product-button product-button-secondary" type="submit">Buscar</button>
        <button class="product-button product-button-plain" type="reset">Limpiar</button>
    </form>

    <div class="products-table-wrap">
        <table class="products-table">
            <thead>
            <tr>
                <th>ID</th><th>Código</th><th>Códigos de barras</th><th>Nombre</th><th>Proveedor</th><th>Categoría</th>
                <th>Impuesto</th><th>Precio neto</th><th>Stock</th><th>Estado</th>
                <c:if test="${isAdmin}"><th>Acciones</th></c:if>
            </tr>
            </thead>
            <tbody id="products-body">
            <tr><td colspan="${isAdmin ? 11 : 10}" class="products-state">Cargando productos...</td></tr>
            </tbody>
        </table>
    </div>

    <div class="products-table-footer">
        <span id="products-count" aria-live="polite"></span>
        <nav class="products-pagination" aria-label="Paginación de productos">
            <button type="button" class="product-button product-button-plain" id="products-previous">Anterior</button>
            <span id="products-page"></span>
            <button type="button" class="product-button product-button-plain" id="products-next">Siguiente</button>
        </nav>
    </div>
</section>

<script>
(() => {
    const root = document.querySelector(".products-page");
    const contextPath = root.dataset.contextPath;
    const isAdmin = root.dataset.admin === "true";
    const filters = document.getElementById("product-filters");
    const body = document.getElementById("products-body");
    const count = document.getElementById("products-count");
    const pageLabel = document.getElementById("products-page");
    const previous = document.getElementById("products-previous");
    const next = document.getElementById("products-next");
    let page = 1;
    let totalPages = 1;
    let searchTimer;

    function addCell(row, value) {
        const cell = document.createElement("td");
        cell.textContent = value == null || value === "" ? "—" : value;
        row.appendChild(cell);
    }

    function showState(message) {
        body.replaceChildren();
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = isAdmin ? 11 : 10;
        cell.className = "products-state";
        cell.textContent = message;
        row.appendChild(cell);
        body.appendChild(row);
    }

    function renderProducts(products) {
        body.replaceChildren();
        if (products.length === 0) {
            showState("No se encontraron productos con esos filtros.");
            return;
        }
        products.forEach((product) => {
            const row = document.createElement("tr");
            addCell(row, product.id);
            addCell(row, product.code);
            addCell(row, (product.barCodes || []).join(", "));
            addCell(row, product.name);
            addCell(row, product.supplier);
            addCell(row, product.category);
            addCell(row, product.taxRateName);
            addCell(row, Number(product.salePriceNet).toLocaleString("es-AR", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }));
            addCell(row, product.stock + " (mín. " + product.minStock + ")");
            addCell(row, product.active ? "Activo" : "Inactivo");
            if (isAdmin) {
                const actions = document.createElement("td");
                actions.className = "product-actions";
                const edit = document.createElement("a");
                edit.className = "product-button product-button-plain";
                edit.href = contextPath + "/products/edit?id=" + encodeURIComponent(product.id);
                edit.textContent = product.active ? "Editar" : "Reactivar";
                actions.appendChild(edit);
                if (product.active) {
                    const remove = document.createElement("button");
                    remove.type = "button";
                    remove.className = "product-button product-button-danger";
                    remove.textContent = "Desactivar";
                    remove.addEventListener("click", () => deactivateProduct(product.id));
                    actions.appendChild(remove);
                }
                row.appendChild(actions);
            }
            body.appendChild(row);
        });
    }

    async function loadProducts() {
        showState("Cargando productos...");
        const query = new URLSearchParams(new FormData(filters));
        query.set("page", page);
        try {
            const response = await fetch(contextPath + "/products/data?" + query.toString(), {
                headers: { "Accept": "application/json" }
            });
            if (!response.ok) throw new Error("No se pudieron cargar los productos.");
            const data = await response.json();
            page = data.page;
            totalPages = data.totalPages;
            renderProducts(data.items);
            count.textContent = data.totalItems + (data.totalItems === 1 ? " producto" : " productos");
            pageLabel.textContent = "Página " + page + " de " + totalPages;
            previous.disabled = page <= 1;
            next.disabled = page >= totalPages;
        } catch (error) {
            showState(error.message);
        }
    }

    async function deactivateProduct(id) {
        if (!window.confirm("¿Quieres desactivar este producto?")) return;
        const response = await fetch(contextPath + "/products", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: new URLSearchParams({ id })
        });
        if (!response.ok) {
            window.alert("No se pudo desactivar el producto.");
            return;
        }
        await loadProducts();
    }

    filters.addEventListener("submit", (event) => {
        event.preventDefault();
        page = 1;
        loadProducts();
    });
    filters.addEventListener("input", () => {
        window.clearTimeout(searchTimer);
        searchTimer = window.setTimeout(() => {
            page = 1;
            loadProducts();
        }, 300);
    });
    filters.addEventListener("reset", () => window.setTimeout(() => {
        page = 1;
        loadProducts();
    }, 0));
    previous.addEventListener("click", () => {
        if (page > 1) { page--; loadProducts(); }
    });
    next.addEventListener("click", () => {
        if (page < totalPages) { page++; loadProducts(); }
    });
    loadProducts();
})();
</script>
