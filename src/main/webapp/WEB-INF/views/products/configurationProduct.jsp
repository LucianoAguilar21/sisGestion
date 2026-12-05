<section class="product-configuration-page">
    <div class="products-heading">
        <div>
            <p class="products-eyebrow">Productos</p>
            <h1>Menú de configuración</h1>
            <p>Selecciona qué información del catálogo quieres administrar.</p>
        </div>
        <a class="product-button product-button-plain"
           href="${pageContext.request.contextPath}/products">Volver a productos</a>
    </div>

    <div class="product-configuration-grid">
        <a class="product-configuration-card"
           href="${pageContext.request.contextPath}/suppliers">
            <span class="product-configuration-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none">
                    <path d="M3 21h18M5 21V7l7-4 7 4v14M9 10h.01M15 10h.01M9 14h.01M15 14h.01M10 21v-4h4v4"
                          stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
            </span>
            <span class="product-configuration-copy">
                <strong>Proveedores</strong>
                <span>Administrar los proveedores del negocio.</span>
            </span>
            <span class="product-configuration-arrow" aria-hidden="true">&rarr;</span>
        </a>

        <a class="product-configuration-card"
           href="${pageContext.request.contextPath}/categories">
            <span class="product-configuration-icon" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none">
                    <rect x="3" y="3" width="8" height="8" rx="1.5"
                          stroke="currentColor" stroke-width="1.7"/>
                    <rect x="13" y="3" width="8" height="8" rx="1.5"
                          stroke="currentColor" stroke-width="1.7"/>
                    <rect x="3" y="13" width="8" height="8" rx="1.5"
                          stroke="currentColor" stroke-width="1.7"/>
                    <rect x="13" y="13" width="8" height="8" rx="1.5"
                          stroke="currentColor" stroke-width="1.7"/>
                </svg>
            </span>
            <span class="product-configuration-copy">
                <strong>Categorías</strong>
                <span>Organizar y mantener las categorías de productos.</span>
            </span>
            <span class="product-configuration-arrow" aria-hidden="true">&rarr;</span>
        </a>
    </div>
</section>