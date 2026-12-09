/**
 * ===================================================================
 * Panel de Gestión de Ofertas - Cliente Frontend Vanilla JS
 * Microservicio REST: com.microservicioHSest.api
 * Controlador: /api/ofertas
 * ===================================================================
 */

(function () {
    'use strict';

    // Determinar la URL por defecto según el origen
    const isServedFromSameHost = window.location.protocol.startsWith('http') && window.location.port === '8080';
    const DEFAULT_API_URL = isServedFromSameHost ? '/api/ofertas' : 'http://localhost:8080/api/ofertas';

    // Estado de la aplicación
    const state = {
        apiUrl: localStorage.getItem('api_ofertas_url') || DEFAULT_API_URL,
        currentPage: 0,
        pageSize: 10,
        totalElements: 0,
        totalPages: 0,
        isFirst: true,
        isLast: false,
        ofertas: [],
        filteredOfertas: [],
        editingCategoryId: null,
        selectedCategory: null,
        categoryToDelete: null,
        isInspectorCollapsed: false
    };

    // Referencias al DOM
    const elements = {
        // Navbar & Config
        apiStatusBadge: document.getElementById('apiStatusBadge'),
        apiStatusText: document.getElementById('apiStatusText'),
        apiUrlInput: document.getElementById('apiUrlInput'),
        btnUpdateApiUrl: document.getElementById('btnUpdateApiUrl'),

        // Métricas
        statTotalElements: document.getElementById('statTotalElements'),
        statCurrentPage: document.getElementById('statCurrentPage'),
        statTotalPages: document.getElementById('statTotalPages'),
        statDisplayedElements: document.getElementById('statDisplayedElements'),

        // Toolbar
        pageSizeSelect: document.getElementById('pageSizeSelect'),
        searchInput: document.getElementById('searchInput'),
        btnNewCategory: document.getElementById('btnNewCategory'),
        btnRefresh: document.getElementById('btnRefresh'),
        quickFindIdInput: document.getElementById('quickFindIdInput'),
        btnQuickFind: document.getElementById('btnQuickFind'),
        quickDeleteIdInput: document.getElementById('quickDeleteIdInput'),
        btnQuickDelete: document.getElementById('btnQuickDelete'),

        // Tabla & Estados
        ofertasTable: document.getElementById('ofertasTable'),
        ofertasTableBody: document.getElementById('ofertasTableBody'),
        loadingState: document.getElementById('loadingState'),
        emptyState: document.getElementById('emptyState'),
        paginationFooter: document.getElementById('paginationFooter'),
        paginationInfo: document.getElementById('paginationInfo'),
        paginationButtons: document.getElementById('paginationButtons'),

        // Inspector HTTP
        inspectorHeader: document.getElementById('inspectorHeader'),
        inspectorBody: document.getElementById('inspectorBody'),
        responseStatusBadge: document.getElementById('responseStatusBadge'),
        responseTime: document.getElementById('responseTime'),
        jsonResponseDisplay: document.getElementById('jsonResponseDisplay'),
        btnToggleInspector: document.getElementById('btnToggleInspector'),

        // Modal Formulario (Crear / Editar)
        formModal: document.getElementById('formModal'),
        formModalTitle: document.getElementById('formModalTitle'),
        categoryForm: document.getElementById('categoryForm'),
        categoryNameInput: document.getElementById('categoryNameInput'),
        categoryDescInput: document.getElementById('categoryDescInput'),
        categoryStateInput: document.getElementById('categoryStateInput'),
        btnCancelForm: document.getElementById('btnCancelForm'),
        btnSubmitForm: document.getElementById('btnSubmitForm'),

        // Modal Detalle (GET /{id})
        detailModal: document.getElementById('detailModal'),
        detailCategoryId: document.getElementById('detailCategoryId'),
        detailCategoryName: document.getElementById('detailCategoryName'),
        detailCategoryDesc: document.getElementById('detailCategoryDesc'),
        detailCategoryState: document.getElementById('detailCategoryState'),
        btnCloseDetail: document.getElementById('btnCloseDetail'),
        btnEditFromDetail: document.getElementById('btnEditFromDetail'),

        // Modal de Eliminación
        deleteModal: document.getElementById('deleteModal'),
        deleteCategoryName: document.getElementById('deleteCategoryName'),
        deleteCategoryId: document.getElementById('deleteCategoryId'),
        deleteCategoryDesc: document.getElementById('deleteCategoryDesc'),
        btnCancelDelete: document.getElementById('btnCancelDelete'),
        btnConfirmDelete: document.getElementById('btnConfirmDelete'),

        // Toasts
        toastContainer: document.getElementById('toastContainer')
    };

    // ===================================================================
    // INICIALIZACIÓN
    // ===================================================================
    function init() {
        elements.apiUrlInput.value = state.apiUrl;
        setupEventListeners();
        cargarOfertas(state.currentPage, state.pageSize);
    }

    // ===================================================================
    // CONFIGURACIÓN DE EVENT LISTENERS
    // ===================================================================
    function setupEventListeners() {
        // Actualizar URL de la API
        elements.btnUpdateApiUrl.addEventListener('click', () => {
            const newUrl = elements.apiUrlInput.value.trim().replace(/\/+$/, '');
            if (newUrl) {
                state.apiUrl = newUrl;
                elements.apiUrlInput.value = newUrl;
                localStorage.setItem('api_ofertas_url', newUrl);
                showToast('success', 'URL Actualizada', `Nueva URL configurada: ${newUrl}`);
                cargarOfertas(0, state.pageSize);
            }
        });

        // Selector de tamaño de página
        elements.pageSizeSelect.addEventListener('change', (e) => {
            state.pageSize = parseInt(e.target.value, 10);
            state.currentPage = 0;
            cargarOfertas(state.currentPage, state.pageSize);
        });

        // Nueva oferta
        elements.btnNewCategory.addEventListener('click', () => {
            abrirModalFormulario(null);
        });

        // Botón Refrescar
        elements.btnRefresh.addEventListener('click', () => {
            animateRefreshButton(true);
            cargarOfertas(state.currentPage, state.pageSize);
        });

        // Filtro / Búsqueda en tiempo real
        elements.searchInput.addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase().trim();
            filtrarOfertasEnMemoria(query);
        });

        // Consulta rápida por ID
        elements.btnQuickFind.addEventListener('click', () => {
            const idVal = parseInt(elements.quickFindIdInput.value, 10);
            if (isNaN(idVal) || idVal <= 0) {
                showToast('warning', 'ID Inválido', 'Por favor ingresa un número de ID mayor a 0.');
                return;
            }
            consultarOfertaPorId(idVal);
        });

        // Eliminación rápida por ID
        elements.btnQuickDelete.addEventListener('click', () => {
            const idVal = parseInt(elements.quickDeleteIdInput.value, 10);
            if (isNaN(idVal) || idVal <= 0) {
                showToast('warning', 'ID Inválido', 'Por favor ingresa un número de ID mayor a 0.');
                return;
            }
            abrirModalEliminar({ id: idVal, nombre: 'Oferta #' + idVal, descripcion: 'Eliminación directa por ID' });
        });

        // Formulario Crear / Editar
        elements.btnCancelForm.addEventListener('click', cerrarModalFormulario);
        elements.categoryForm.addEventListener('submit', manejarSubmitFormulario);

        // Modal Detalle
        elements.btnCloseDetail.addEventListener('click', cerrarModalDetalle);
        elements.btnEditFromDetail.addEventListener('click', () => {
            const cat = state.selectedCategory;
            cerrarModalDetalle();
            if (cat) {
                abrirModalFormulario(cat);
            }
        });

        // Modal Cancelar / Confirmar eliminación
        elements.btnCancelDelete.addEventListener('click', cerrarModalEliminar);
        elements.btnConfirmDelete.addEventListener('click', confirmarEliminacion);

        // Cerrar modales al hacer clic en el backdrop
        elements.formModal.addEventListener('click', (e) => {
            if (e.target === elements.formModal) cerrarModalFormulario();
        });
        elements.detailModal.addEventListener('click', (e) => {
            if (e.target === elements.detailModal) cerrarModalDetalle();
        });
        elements.deleteModal.addEventListener('click', (e) => {
            if (e.target === elements.deleteModal) cerrarModalEliminar();
        });

        // Cerrar modales con tecla ESC
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                if (elements.formModal.style.display !== 'none') cerrarModalFormulario();
                if (elements.detailModal.style.display !== 'none') cerrarModalDetalle();
                if (elements.deleteModal.style.display !== 'none') cerrarModalEliminar();
            }
        });

        // Toggle Consola Inspector
        elements.inspectorHeader.addEventListener('click', toggleInspector);
    }

    // ===================================================================
    // LLAMADAS AL CONTROLADOR REST
    // ===================================================================

    /**
     * Consulta paginada de ofertas: GET /api/ofertas?page={page}&size={size}
     */
    async function cargarOfertas(page = 0, size = 10) {
        mostrarCargando(true);
        const url = `${state.apiUrl}?page=${page}&size=${size}`;

        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'GET',
                headers: { 'Accept': 'application/json' }
            });
            const duracion = Math.round(performance.now() - inicio);
            const data = await parseJsonSafe(response);

            actualizarInspector(response.status, data, duracion);

            if (response.ok && data.data) {
                actualizarEstadoConexion(true, `Conectado (${response.status})`);
                const pageData = data.data;
                state.currentPage = pageData.page;
                state.pageSize = pageData.size;
                state.totalElements = pageData.totalElements;
                state.totalPages = pageData.totalPages;
                state.isFirst = pageData.first;
                state.isLast = pageData.last;
                state.ofertas = pageData.content || [];
                state.filteredOfertas = [...state.ofertas];

                if (elements.searchInput.value.trim() !== '') {
                    filtrarOfertasEnMemoria(elements.searchInput.value.trim().toLowerCase());
                } else {
                    renderizarTabla(state.filteredOfertas);
                }

                actualizarMetricas();
                renderizarPaginacion();
            } else {
                actualizarEstadoConexion(false, `Error HTTP ${response.status}`);
                showToast('error', `Error ${data.status || response.status}`, data.message || 'Error al consultar ofertas.');
                state.ofertas = [];
                state.filteredOfertas = [];
                renderizarTabla([]);
                actualizarMetricas();
                renderizarPaginacion();
            }
        } catch (error) {
            console.error('Error al conectar con la API:', error);
            actualizarEstadoConexion(false, 'Servidor no disponible');
            actualizarInspector(0, { error: error.message, detalle: 'No se pudo conectar con el microservicio en ' + url }, 0);
            showToast('error', 'Error de Conexión', 'No se pudo comunicar con el servidor en ' + state.apiUrl + '. ¿Está corriendo Spring Boot?');
            state.ofertas = [];
            state.filteredOfertas = [];
            renderizarTabla([]);
            actualizarMetricas();
            renderizarPaginacion();
        } finally {
            mostrarCargando(false);
            animateRefreshButton(false);
        }
    }

    /**
     * Consulta individual por ID: GET /api/ofertas/{id}
     */
    async function consultarOfertaPorId(id) {
        const url = `${state.apiUrl}/${id}`;
        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'GET',
                headers: { 'Accept': 'application/json' }
            });
            const duracion = Math.round(performance.now() - inicio);
            const data = await parseJsonSafe(response);

            actualizarInspector(response.status, data, duracion);

            if (response.ok && data.data) {
                abrirModalDetalle(data.data);
                showToast('success', 'Oferta Encontrada', data.message || `Oferta #${id} consultada.`);
            } else {
                showToast('error', `Error (${data.status || response.status})`, data.message || `No se encontró la oferta #${id}.`);
            }
        } catch (error) {
            console.error('Error al consultar oferta por ID:', error);
            actualizarInspector(0, { error: error.message, url }, 0);
            showToast('error', 'Fallo de Red', 'No se pudo consultar la oferta por ID.');
        }
    }

    /**
     * Creación de oferta: POST /api/ofertas
     */
    async function crearOferta(payload) {
        const url = state.apiUrl;
        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(payload)
            });
            const duracion = Math.round(performance.now() - inicio);
            const data = await parseJsonSafe(response);

            actualizarInspector(response.status, data, duracion);

            if (response.ok) {
                cerrarModalFormulario();
                showToast('success', 'Oferta Creada', data.message || 'Oferta registrada exitosamente.');
                cargarOfertas(state.currentPage, state.pageSize);
            } else {
                showToast('error', `Error al Crear (${data.status || response.status})`, data.message || 'No fue posible crear la oferta.');
            }
        } catch (error) {
            console.error('Error al crear oferta:', error);
            actualizarInspector(0, { error: error.message, url }, 0);
            showToast('error', 'Fallo de Red', 'Error al enviar la solicitud de creación.');
        }
    }

    /**
     * Actualización de oferta: PUT /api/ofertas/{id}
     */
    async function actualizarOferta(id, payload) {
        const url = `${state.apiUrl}/${id}`;
        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json'
                },
                body: JSON.stringify(payload)
            });
            const duracion = Math.round(performance.now() - inicio);
            const data = await parseJsonSafe(response);

            actualizarInspector(response.status, data, duracion);

            if (response.ok) {
                cerrarModalFormulario();
                showToast('success', 'Oferta Actualizada', data.message || `Oferta #${id} actualizada exitosamente.`);
                cargarOfertas(state.currentPage, state.pageSize);
            } else {
                showToast('error', `Error al Actualizar (${data.status || response.status})`, data.message || 'No fue posible actualizar la oferta.');
            }
        } catch (error) {
            console.error('Error al actualizar oferta:', error);
            actualizarInspector(0, { error: error.message, url }, 0);
            showToast('error', 'Fallo de Red', 'Error al enviar la solicitud de actualización.');
        }
    }

    /**
     * Eliminación de oferta: DELETE /api/ofertas/{id}
     */
    async function eliminarOferta(id) {
        const url = `${state.apiUrl}/${id}`;

        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'DELETE',
                headers: { 'Accept': 'application/json' }
            });
            const duracion = Math.round(performance.now() - inicio);
            const data = await parseJsonSafe(response);

            actualizarInspector(response.status, data, duracion);

            if (response.ok) {
                showToast('success', 'Oferta Eliminada', data.message || `Oferta con ID ${id} eliminada.`);

                if (state.ofertas.length === 1 && state.currentPage > 0) {
                    state.currentPage -= 1;
                }
                cargarOfertas(state.currentPage, state.pageSize);
            } else {
                showToast('error', `Error al Eliminar (${data.status || response.status})`, data.message || 'No fue posible eliminar la oferta.');
            }
        } catch (error) {
            console.error('Error al intentar eliminar oferta:', error);
            actualizarInspector(0, { error: error.message, url }, 0);
            showToast('error', 'Fallo de Red', 'Error al procesar la solicitud de eliminación.');
        }
    }

    // ===================================================================
    // RENDERIZADO DE LA INTERFAZ
    // ===================================================================

    function renderizarTabla(ofertas) {
        elements.ofertasTableBody.innerHTML = '';

        if (!ofertas || ofertas.length === 0) {
            elements.ofertasTable.style.display = 'none';
            elements.emptyState.style.display = 'flex';
            elements.statDisplayedElements.textContent = '0';
            return;
        }

        elements.ofertasTable.style.display = 'table';
        elements.emptyState.style.display = 'none';
        elements.statDisplayedElements.textContent = ofertas.length;

        ofertas.forEach(cat => {
            const tr = document.createElement('tr');

            const estadoBadge = cat.estado
                ? `<span class="badge-state active">● Activa</span>`
                : `<span class="badge-state inactive">○ Inactiva</span>`;

            tr.innerHTML = `
                <td><span class="category-id-badge">#${cat.id}</span></td>
                <td>
                    <span class="category-title">${escapeHtml(cat.nombre)}</span>
                </td>
                <td>
                    <span class="category-desc" title="${escapeHtml(cat.descripcion || 'Sin descripción')}">
                        ${escapeHtml(cat.descripcion || '—')}
                    </span>
                </td>
                <td>${estadoBadge}</td>
                <td style="text-align: center;">
                    <div class="row-actions">
                        <button class="btn-edit-row" data-id="${cat.id}" title="Editar Oferta">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                            </svg>
                            <span>Editar</span>
                        </button>
                        <button class="btn-delete-row" data-id="${cat.id}" title="Eliminar Oferta">
                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <polyline points="3 6 5 6 21 6"></polyline>
                                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                            </svg>
                            <span>Eliminar</span>
                        </button>
                    </div>
                </td>
            `;

            tr.querySelector('.btn-edit-row').addEventListener('click', () => {
                abrirModalFormulario(cat);
            });

            tr.querySelector('.btn-delete-row').addEventListener('click', () => {
                abrirModalEliminar(cat);
            });

            elements.ofertasTableBody.appendChild(tr);
        });
    }

    function renderizarPaginacion() {
        elements.paginationButtons.innerHTML = '';

        if (state.totalPages <= 0) {
            elements.paginationInfo.textContent = 'Sin registros disponibles';
            return;
        }

        const inicio = (state.currentPage * state.pageSize) + 1;
        const fin = Math.min((state.currentPage + 1) * state.pageSize, state.totalElements);
        elements.paginationInfo.textContent = `Mostrando ${inicio} a ${fin} de ${state.totalElements} ofertas (Pág. ${state.currentPage + 1} de ${state.totalPages})`;

        elements.paginationButtons.appendChild(crearBotonPaginacion('«', 0, state.isFirst, 'Primera Página'));
        elements.paginationButtons.appendChild(crearBotonPaginacion('‹ Ant', state.currentPage - 1, state.isFirst, 'Página Anterior'));

        const maxBotones = 5;
        let startPage = Math.max(0, state.currentPage - Math.floor(maxBotones / 2));
        let endPage = Math.min(state.totalPages - 1, startPage + maxBotones - 1);

        if (endPage - startPage + 1 < maxBotones) {
            startPage = Math.max(0, endPage - maxBotones + 1);
        }

        for (let i = startPage; i <= endPage; i++) {
            const btnPage = crearBotonPaginacion((i + 1).toString(), i, false);
            if (i === state.currentPage) {
                btnPage.classList.add('active');
            }
            elements.paginationButtons.appendChild(btnPage);
        }

        elements.paginationButtons.appendChild(crearBotonPaginacion('Sig ›', state.currentPage + 1, state.isLast, 'Página Siguiente'));
        elements.paginationButtons.appendChild(crearBotonPaginacion('»', state.totalPages - 1, state.isLast, 'Última Página'));
    }

    function crearBotonPaginacion(texto, targetPage, disabled = false, title = '') {
        const btn = document.createElement('button');
        btn.className = 'page-btn';
        btn.textContent = texto;
        if (title) btn.title = title;
        if (disabled) {
            btn.disabled = true;
        } else {
            btn.addEventListener('click', () => {
                if (targetPage !== state.currentPage && targetPage >= 0 && targetPage < state.totalPages) {
                    state.currentPage = targetPage;
                    cargarOfertas(state.currentPage, state.pageSize);
                }
            });
        }
        return btn;
    }

    function actualizarMetricas() {
        elements.statTotalElements.textContent = state.totalElements;
        elements.statCurrentPage.textContent = state.totalPages > 0 ? (state.currentPage + 1) : 0;
        elements.statTotalPages.textContent = state.totalPages;
        elements.statDisplayedElements.textContent = state.filteredOfertas.length;
    }

    function filtrarOfertasEnMemoria(termino) {
        if (!termino) {
            state.filteredOfertas = [...state.ofertas];
        } else {
            state.filteredOfertas = state.ofertas.filter(c => {
                const nombre = (c.nombre || '').toLowerCase();
                const desc = (c.descripcion || '').toLowerCase();
                const id = c.id.toString();
                return nombre.includes(termino) || desc.includes(termino) || id.includes(termino);
            });
        }
        renderizarTabla(state.filteredOfertas);
    }

    // ===================================================================
    // MODALES (CREAR/EDITAR, DETALLE Y ELIMINACIÓN)
    // ===================================================================
    function abrirModalFormulario(oferta) {
        if (oferta) {
            state.editingCategoryId = oferta.id;
            elements.formModalTitle.textContent = `Editar Oferta #${oferta.id}`;
            elements.btnSubmitForm.textContent = 'Actualizar Oferta';
            elements.categoryNameInput.value = oferta.nombre || '';
            elements.categoryDescInput.value = oferta.descripcion || '';
            elements.categoryStateInput.checked = Boolean(oferta.estado);
        } else {
            state.editingCategoryId = null;
            elements.formModalTitle.textContent = 'Nueva Oferta';
            elements.btnSubmitForm.textContent = 'Crear Oferta';
            elements.categoryForm.reset();
            elements.categoryStateInput.checked = true;
        }
        elements.formModal.style.display = 'flex';
        elements.categoryNameInput.focus();
    }

    function cerrarModalFormulario() {
        elements.formModal.style.display = 'none';
        state.editingCategoryId = null;
        elements.categoryForm.reset();
    }

    function manejarSubmitFormulario(e) {
        e.preventDefault();
        const nombre = elements.categoryNameInput.value.trim();
        const descripcion = elements.categoryDescInput.value.trim();
        const estado = elements.categoryStateInput.checked;

        if (!nombre) {
            showToast('warning', 'Campo Obligatorio', 'El nombre de la oferta es obligatorio.');
            elements.categoryNameInput.focus();
            return;
        }

        const payload = {
            id: state.editingCategoryId || 0,
            nombre,
            descripcion: descripcion || null,
            estado
        };

        if (state.editingCategoryId !== null) {
            actualizarOferta(state.editingCategoryId, payload);
        } else {
            crearOferta(payload);
        }
    }

    function abrirModalDetalle(oferta) {
        state.selectedCategory = oferta;
        elements.detailCategoryId.textContent = '#' + oferta.id;
        elements.detailCategoryName.textContent = oferta.nombre || '—';
        elements.detailCategoryDesc.textContent = oferta.descripcion || 'Sin descripción';
        elements.detailCategoryState.innerHTML = oferta.estado
            ? '<span class="badge-state active">● Activa</span>'
            : '<span class="badge-state inactive">○ Inactiva</span>';
        elements.detailModal.style.display = 'flex';
    }

    function cerrarModalDetalle() {
        elements.detailModal.style.display = 'none';
        state.selectedCategory = null;
    }

    function abrirModalEliminar(oferta) {
        state.categoryToDelete = oferta;
        elements.deleteCategoryName.textContent = oferta.nombre || 'Oferta sin nombre';
        elements.deleteCategoryId.textContent = '#' + oferta.id;
        elements.deleteCategoryDesc.textContent = oferta.descripcion || 'Sin descripción';
        elements.deleteModal.style.display = 'flex';
    }

    function cerrarModalEliminar() {
        elements.deleteModal.style.display = 'none';
        state.categoryToDelete = null;
    }

    function confirmarEliminacion() {
        if (state.categoryToDelete) {
            const id = state.categoryToDelete.id;
            cerrarModalEliminar();
            eliminarOferta(id);
        }
    }

    // ===================================================================
    // CONSOLA / INSPECTOR DE RESPUESTAS HTTP
    // ===================================================================
    function actualizarInspector(status, data, duracionMs = 0) {
        const now = new Date().toLocaleTimeString();
        elements.responseTime.textContent = `Hora: ${now} (${duracionMs}ms)`;

        elements.responseStatusBadge.className = 'badge';
        if (status >= 200 && status < 300) {
            elements.responseStatusBadge.classList.add('badge-success');
            elements.responseStatusBadge.textContent = `Status: ${status} OK`;
        } else if (status === 400 || status === 404) {
            elements.responseStatusBadge.classList.add('badge-warning');
            elements.responseStatusBadge.textContent = status === 404
                ? 'Status: 404 Not Found'
                : 'Status: 400 Bad Request';
        } else if (status >= 500) {
            elements.responseStatusBadge.classList.add('badge-danger');
            elements.responseStatusBadge.textContent = `Status: ${status} Error`;
        } else {
            elements.responseStatusBadge.classList.add('badge-neutral');
            elements.responseStatusBadge.textContent = status ? `Status: ${status}` : 'Sin Conexión';
        }

        elements.jsonResponseDisplay.textContent = JSON.stringify(data, null, 2);
    }

    function toggleInspector() {
        state.isInspectorCollapsed = !state.isInspectorCollapsed;
        if (state.isInspectorCollapsed) {
            elements.inspectorBody.classList.add('collapsed');
            elements.btnToggleInspector.style.transform = 'rotate(180deg)';
        } else {
            elements.inspectorBody.classList.remove('collapsed');
            elements.btnToggleInspector.style.transform = 'rotate(0deg)';
        }
    }

    // ===================================================================
    // UTILIDADES
    // ===================================================================
    async function parseJsonSafe(response) {
        try {
            return await response.json();
        } catch (err) {
            return { status: response.status, message: 'Respuesta no parseable como JSON' };
        }
    }

    function actualizarEstadoConexion(online, texto) {
        elements.apiStatusBadge.className = 'api-status-badge ' + (online ? 'online' : 'offline');
        elements.apiStatusText.textContent = texto;
    }

    function mostrarCargando(cargando) {
        if (cargando) {
            elements.loadingState.style.display = 'flex';
            elements.ofertasTable.style.display = 'none';
            elements.emptyState.style.display = 'none';
        } else {
            elements.loadingState.style.display = 'none';
        }
    }

    function animateRefreshButton(animating) {
        const icon = elements.btnRefresh.querySelector('.spin-icon');
        if (icon) {
            if (animating) icon.classList.add('spinning');
            else icon.classList.remove('spinning');
        }
    }

    function escapeHtml(texto) {
        if (!texto) return '';
        const map = {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#039;'
        };
        return texto.toString().replace(/[&<>"']/g, m => map[m]);
    }

    function showToast(tipo, titulo, mensaje) {
        const toast = document.createElement('div');
        toast.className = `toast ${tipo}`;

        const iconSvg = tipo === 'success'
            ? `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2"><polyline points="20 6 9 17 4 12"></polyline></svg>`
            : tipo === 'warning'
            ? `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#f59e0b" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>`
            : `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="15" y1="9" x2="9" y2="15"></line><line x1="9" y1="9" x2="15" y2="15"></line></svg>`;

        toast.innerHTML = `
            <div class="toast-icon">${iconSvg}</div>
            <div class="toast-content">
                <span class="toast-title">${escapeHtml(titulo)}</span>
                <span class="toast-message">${escapeHtml(mensaje)}</span>
            </div>
        `;

        elements.toastContainer.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(100%)';
            setTimeout(() => toast.remove(), 300);
        }, 4000);
    }

    document.addEventListener('DOMContentLoaded', init);
})();
