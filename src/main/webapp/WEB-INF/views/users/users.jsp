<section class="products-page users-page" data-context-path="${pageContext.request.contextPath}">
    <div class="products-heading">
        <div>
            <p class="products-eyebrow">Administración</p>
            <h1>Usuarios</h1>
            <p>Administra el acceso y los roles de usuario.</p>
        </div>
        <a class="product-button product-button-primary"
           href="${pageContext.request.contextPath}/users/create">Nuevo usuario</a>
    </div>

    <c:if test="${not empty param.created}">
        <div class="product-notice">Usuario creado correctamente.</div>
    </c:if>
    <c:if test="${not empty param.updated}">
        <div class="product-notice">Usuario actualizado correctamente.</div>
    </c:if>

    <form class="products-filters" id="user-filters">
        <label>Buscar usuario
            <input type="search" name="search" placeholder="Nombre, correo o rol">
        </label>
        <button class="product-button product-button-secondary" type="submit">Buscar</button>
        <button class="product-button product-button-plain" type="reset">Limpiar</button>
    </form>

    <div class="products-table-wrap">
        <table class="products-table">
            <thead>
            <tr><th>ID</th><th>Nombre</th><th>Correo electrónico</th><th>Rol</th><th>Estado</th><th>Acciones</th></tr>
            </thead>
            <tbody id="users-body">
            <tr><td colspan="6" class="products-state">Cargando usuarios...</td></tr>
            </tbody>
        </table>
    </div>

    <div class="products-table-footer">
        <span id="users-count" aria-live="polite"></span>
        <nav class="products-pagination" aria-label="Paginación de usuarios">
            <button type="button" class="product-button product-button-plain" id="users-previous">Anterior</button>
            <span id="users-page"></span>
            <button type="button" class="product-button product-button-plain" id="users-next">Siguiente</button>
        </nav>
    </div>
</section>

<script>
(() => {
    const root = document.querySelector(".users-page");
    const contextPath = root.dataset.contextPath;
    const filters = document.getElementById("user-filters");
    const body = document.getElementById("users-body");
    const count = document.getElementById("users-count");
    const pageLabel = document.getElementById("users-page");
    const previous = document.getElementById("users-previous");
    const next = document.getElementById("users-next");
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
        cell.textContent = value == null ? "" : value;
        row.appendChild(cell);
    }

    function renderUsers(users) {
        body.replaceChildren();
        if (users.length === 0) {
            showState("No se encontraron usuarios.");
            return;
        }
        users.forEach((user) => {
            const row = document.createElement("tr");
            addCell(row, user.id);
            addCell(row, user.name);
            addCell(row, user.email);
            addCell(row, user.role);
            addCell(row, user.active ? "Activo" : "Inactivo");
            const actions = document.createElement("td");
            actions.className = "product-actions";
            const edit = document.createElement("a");
            edit.className = "product-button product-button-plain";
            edit.href = contextPath + "/users/edit?id=" + encodeURIComponent(user.id);
            edit.textContent = "Editar";
            actions.appendChild(edit);
            if (user.active) {
                const deactivate = document.createElement("button");
                deactivate.type = "button";
                deactivate.className = "product-button product-button-danger";
                deactivate.textContent = "Desactivar";
                deactivate.addEventListener("click", () => deactivateUser(user.id));
                actions.appendChild(deactivate);
            }
            row.appendChild(actions);
            body.appendChild(row);
        });
    }

    async function loadUsers() {
        showState("Cargando usuarios...");
        const query = new URLSearchParams(new FormData(filters));
        query.set("page", page);
        try {
            const response = await fetch(contextPath + "/users/data?" + query.toString(), {
                headers: { "Accept": "application/json" }
            });
            if (!response.ok) throw new Error("No se pudieron cargar los usuarios.");
            const data = await response.json();
            page = data.page;
            totalPages = data.totalPages;
            renderUsers(data.items);
            count.textContent = data.totalItems + (data.totalItems === 1 ? " usuario" : " usuarios");
            pageLabel.textContent = "Página " + page + " de " + totalPages;
            previous.disabled = page <= 1;
            next.disabled = page >= totalPages;
        } catch (error) {
            showState(error.message);
        }
    }

    async function deactivateUser(id) {
        if (!window.confirm("¿Quieres desactivar este usuario?")) return;
        const response = await fetch(contextPath + "/users", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: new URLSearchParams({ id })
        });
        if (!response.ok) {
            window.alert("No se pudo desactivar el usuario.");
            return;
        }
        await loadUsers();
    }

    filters.addEventListener("submit", (event) => {
        event.preventDefault();
        page = 1;
        loadUsers();
    });
    filters.addEventListener("input", () => {
        window.clearTimeout(searchTimer);
        searchTimer = window.setTimeout(() => {
            page = 1;
            loadUsers();
        }, 300);
    });
    filters.addEventListener("reset", () => window.setTimeout(() => {
        page = 1;
        loadUsers();
    }, 0));
    previous.addEventListener("click", () => {
        if (page > 1) { page--; loadUsers(); }
    });
    next.addEventListener("click", () => {
        if (page < totalPages) { page++; loadUsers(); }
    });
    loadUsers();
})();
</script>
