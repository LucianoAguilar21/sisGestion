<section class="products-page categories-page" data-context-path="${pageContext.request.contextPath}">
    <div class="products-heading">
        <div>
            <p class="products-eyebrow">Configuración</p>
            <h1>Categorías</h1>
            <p>Organiza los productos en categorías.</p>
        </div>
        <a class="product-button product-button-primary"
           href="${pageContext.request.contextPath}/categories/create">Nueva categoría</a>
    </div>

    <c:if test="${not empty param.created}">
        <div class="product-notice">Categoría creada correctamente.</div>
    </c:if>
    <c:if test="${not empty param.updated}">
        <div class="product-notice">Categoría actualizada correctamente.</div>
    </c:if>

    <form class="products-filters" id="category-filters">
        <label>Buscar categoría
            <input type="search" name="search" placeholder="Nombre o descripción">
        </label>
        <button class="product-button product-button-secondary" type="submit">Buscar</button>
        <button class="product-button product-button-plain" type="reset">Limpiar</button>
    </form>

    <div class="products-table-wrap">
        <table class="products-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Nombre</th>
                <th>Descripción</th>
                <th>Estado</th>
                <th>Fecha de creación</th>
                <th>Acciones</th>
            </tr>
            </thead>
            <tbody id="categories-body">
            <tr><td colspan="6" class="products-state">Cargando categorías...</td></tr>
            </tbody>
        </table>
    </div>

    <div class="products-table-footer">
        <span id="categories-count" aria-live="polite"></span>
        <nav class="products-pagination" aria-label="Paginación de categorías">
            <button type="button" class="product-button product-button-plain" id="categories-previous">Anterior</button>
            <span id="categories-page"></span>
            <button type="button" class="product-button product-button-plain" id="categories-next">Siguiente</button>
        </nav>
    </div>
</section>

<script>
(() => {
    const root = document.querySelector(".categories-page");
    const contextPath = root.dataset.contextPath;
    const filters = document.getElementById("category-filters");
    const body = document.getElementById("categories-body");
    const count = document.getElementById("categories-count");
    const pageLabel = document.getElementById("categories-page");
    const previous = document.getElementById("categories-previous");
    const next = document.getElementById("categories-next");
    let page = 1;
    let totalPages = 1;
    let searchTimer;

    function showState(message) {
        body.replaceChildren();
        const row = document.createElement("tr");
        const cell = document.createElement("td");
        cell.colSpan = 6;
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

    function renderCategories(categories) {
        body.replaceChildren();
        if (categories.length === 0) {
            showState("No se encontraron categorías.");
            return;
        }
        categories.forEach((category) => {
            const row = document.createElement("tr");
            addCell(row, category.id);
            addCell(row, category.name);
            addCell(row, category.description);
            addCell(row, category.active ? "Activa" : "Inactiva");
            addCell(row, category.createdAt);

            const actions = document.createElement("td");
            actions.className = "product-actions";
            const edit = document.createElement("a");
            edit.className = "product-button product-button-plain";
            edit.href = contextPath + "/categories/edit?id=" + encodeURIComponent(category.id);
            edit.textContent = category.active ? "Editar" : "Reactivar";
            actions.appendChild(edit);
            if (category.active) {
                const deactivate = document.createElement("button");
                deactivate.type = "button";
                deactivate.className = "product-button product-button-danger";
                deactivate.textContent = "Desactivar";
                deactivate.addEventListener("click", () => deactivateCategory(category.id));
                actions.appendChild(deactivate);
            }
            row.appendChild(actions);
            body.appendChild(row);
        });
    }

    async function loadCategories() {
        showState("Cargando categorías...");
        const query = new URLSearchParams(new FormData(filters));
        query.set("page", page);
        try {
            const response = await fetch(contextPath + "/categories/data?" + query.toString(), {
                headers: { "Accept": "application/json" }
            });
            if (!response.ok) throw new Error("No se pudieron cargar las categorías.");
            const data = await response.json();
            page = data.page;
            totalPages = data.totalPages;
            renderCategories(data.items);
            count.textContent = data.totalItems + (data.totalItems === 1 ? " categoría" : " categorías");
            pageLabel.textContent = "Página " + page + " de " + totalPages;
            previous.disabled = page <= 1;
            next.disabled = page >= totalPages;
        } catch (error) {
            showState(error.message);
        }
    }

    async function deactivateCategory(id) {
        if (!window.confirm("¿Quieres desactivar esta categoría? Los productos existentes conservarán su categoría.")) {
            return;
        }
        const response = await fetch(contextPath + "/categories", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: new URLSearchParams({ id })
        });
        if (!response.ok) {
            window.alert("No se pudo desactivar la categoría.");
            return;
        }
        await loadCategories();
    }

    filters.addEventListener("submit", (event) => {
        event.preventDefault();
        page = 1;
        loadCategories();
    });
    filters.addEventListener("input", () => {
        window.clearTimeout(searchTimer);
        searchTimer = window.setTimeout(() => {
            page = 1;
            loadCategories();
        }, 300);
    });
    filters.addEventListener("reset", () => window.setTimeout(() => {
        page = 1;
        loadCategories();
    }, 0));
    previous.addEventListener("click", () => {
        if (page > 1) { page--; loadCategories(); }
    });
    next.addEventListener("click", () => {
        if (page < totalPages) { page++; loadCategories(); }
    });
    loadCategories();
})();
</script>
