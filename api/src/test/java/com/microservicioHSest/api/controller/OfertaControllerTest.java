package com.microservicioHSest.api.controller;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.exception.GlobalExceptionHandler;
import com.microservicioHSest.api.exception.ResourceNotFoundException;
import com.microservicioHSest.api.model.Oferta;
import com.microservicioHSest.api.service.OfertaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OfertaControllerTest {

    private MockMvc mockMvc;
    private OfertaService ofertaService;

    @BeforeEach
    void setUp() {
        ofertaService = Mockito.mock(OfertaService.class);
        OfertaController controller = new OfertaController(ofertaService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/ofertas - Debería retornar 200 con respuesta paginada")
    void testConsultarOfertasExitoso() throws Exception {
        Oferta c1 = new Oferta(1, "Computadores", "Portátiles y escritorio", true);
        Oferta c2 = new Oferta(2, "Monitores", "Pantallas 4K y gaming", true);
        PageResponse<Oferta> pageResponse = new PageResponse<>(List.of(c1, c2), 0, 10, 2);

        Mockito.when(ofertaService.consultarOfertas(0, 10)).thenReturn(pageResponse);

        mockMvc.perform(get("/api/ofertas")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.content[0].nombre").value("Computadores"))
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    @DisplayName("GET /api/ofertas - Debería retornar 400 Bad Request cuando la página es negativa")
    void testConsultarOfertasPaginaNegativa() throws Exception {
        Mockito.when(ofertaService.consultarOfertas(-1, 10))
                .thenThrow(new BadRequestException("El número de página no puede ser menor a 0."));

        mockMvc.perform(get("/api/ofertas")
                        .param("page", "-1")
                        .param("size", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("El número de página no puede ser menor a 0")));
    }

    @Test
    @DisplayName("GET /api/ofertas/{id} - Debería retornar 200 con la oferta encontrada")
    void testConsultarOfertaPorIdExitoso() throws Exception {
        Oferta oferta = new Oferta(1, "Periféricos", "Teclados y mouse", true);
        Mockito.when(ofertaService.consultarOfertaPorId(1)).thenReturn(oferta);

        mockMvc.perform(get("/api/ofertas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.nombre").value("Periféricos"));
    }

    @Test
    @DisplayName("GET /api/ofertas/{id} - Debería retornar 404 Not Found cuando la oferta no existe")
    void testConsultarOfertaPorIdInexistente() throws Exception {
        Mockito.when(ofertaService.consultarOfertaPorId(999))
                .thenThrow(new ResourceNotFoundException("No existe ninguna oferta con el ID 999."));

        mockMvc.perform(get("/api/ofertas/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("No existe ninguna oferta con el ID 999")));
    }

    @Test
    @DisplayName("GET /api/ofertas/{id} - Debería retornar 400 Bad Request cuando el ID es inválido")
    void testConsultarOfertaPorIdInvalido() throws Exception {
        Mockito.when(ofertaService.consultarOfertaPorId(0))
                .thenThrow(new BadRequestException("El ID de la oferta debe ser un entero positivo mayor a 0."));

        mockMvc.perform(get("/api/ofertas/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("entero positivo mayor a 0")));
    }

    @Test
    @DisplayName("POST /api/ofertas - Debería retornar 201 Created al crear oferta")
    void testCrearOfertaExitoso() throws Exception {
        Oferta creada = new Oferta(1, "Redes", "Routers y switches", true);
        Mockito.when(ofertaService.crearOferta(any(Oferta.class))).thenReturn(creada);

        String json = "{\"nombre\":\"Redes\",\"descripcion\":\"Routers y switches\",\"estado\":true}";

        mockMvc.perform(post("/api/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.nombre").value("Redes"));
    }

    @Test
    @DisplayName("POST /api/ofertas - Debería retornar 400 Bad Request cuando el nombre está vacío")
    void testCrearOfertaNombreVacio() throws Exception {
        Mockito.when(ofertaService.crearOferta(any(Oferta.class)))
                .thenThrow(new BadRequestException("El nombre de la oferta es obligatorio."));

        String json = "{\"nombre\":\"\",\"descripcion\":\"Sin nombre\",\"estado\":true}";

        mockMvc.perform(post("/api/ofertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("El nombre de la oferta es obligatorio")));
    }

    @Test
    @DisplayName("PUT /api/ofertas/{id} - Debería retornar 200 al actualizar oferta existente")
    void testActualizarOfertaExitoso() throws Exception {
        Oferta actualizada = new Oferta(1, "Audio Pro", "Equipos de estudio", true);
        Mockito.when(ofertaService.actualizarOferta(eq(1), any(Oferta.class))).thenReturn(actualizada);

        String json = "{\"nombre\":\"Audio Pro\",\"descripcion\":\"Equipos de estudio\",\"estado\":true}";

        mockMvc.perform(put("/api/ofertas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.nombre").value("Audio Pro"))
                .andExpect(jsonPath("$.data.descripcion").value("Equipos de estudio"));
    }

    @Test
    @DisplayName("PUT /api/ofertas/{id} - Debería retornar 404 Not Found cuando la oferta no existe")
    void testActualizarOfertaInexistente() throws Exception {
        Mockito.when(ofertaService.actualizarOferta(eq(999), any(Oferta.class)))
                .thenThrow(new ResourceNotFoundException("No se puede actualizar la oferta: No existe ninguna oferta con el ID 999."));

        String json = "{\"nombre\":\"Audio Pro\",\"descripcion\":\"Equipos de estudio\",\"estado\":true}";

        mockMvc.perform(put("/api/ofertas/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("No existe ninguna oferta con el ID 999")));
    }

    @Test
    @DisplayName("DELETE /api/ofertas/{id} - Debería retornar 200 al eliminar oferta existente")
    void testEliminarOfertaExitoso() throws Exception {
        doNothing().when(ofertaService).eliminarOferta(1);

        mockMvc.perform(delete("/api/ofertas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value(containsString("eliminada exitosamente")));
    }

    @Test
    @DisplayName("DELETE /api/ofertas/{id} - Debería retornar 404 Not Found cuando la oferta no existe")
    void testEliminarOfertaInexistente() throws Exception {
        doThrow(new ResourceNotFoundException("No se puede eliminar la oferta: No existe ninguna oferta con el ID 999."))
                .when(ofertaService).eliminarOferta(999);

        mockMvc.perform(delete("/api/ofertas/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("No existe ninguna oferta con el ID 999")));
    }

    @Test
    @DisplayName("DELETE /api/ofertas/{id} - Debería retornar 500 cuando ocurre un error en el servidor o BD")
    void testEliminarOfertaErrorServidor() throws Exception {
        doThrow(new RuntimeException("Conexión perdida con la base de datos"))
                .when(ofertaService).eliminarOferta(anyInt());

        mockMvc.perform(delete("/api/ofertas/5"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Conexión perdida con la base de datos")));
    }
}
