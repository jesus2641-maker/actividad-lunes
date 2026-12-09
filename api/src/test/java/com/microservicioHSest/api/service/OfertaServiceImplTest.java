package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.exception.ResourceNotFoundException;
import com.microservicioHSest.api.model.Oferta;
import com.microservicioHSest.api.repository.OfertaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OfertaServiceImplTest {

    private OfertaRepository ofertaRepository;
    private OfertaServiceImpl ofertaService;

    @BeforeEach
    void setUp() {
        ofertaRepository = Mockito.mock(OfertaRepository.class);
        ofertaService = new OfertaServiceImpl(ofertaRepository);
    }

    @Test
    @DisplayName("consultarOfertas - Debería retornar página válida")
    void testConsultarOfertasExitoso() {
        List<Oferta> lista = List.of(
                new Oferta(1, "Laptops", "Portátiles", true),
                new Oferta(2, "Audio", "Auriculares", true)
        );
        when(ofertaRepository.findAll(0, 10)).thenReturn(lista);
        when(ofertaRepository.count()).thenReturn(2L);

        PageResponse<Oferta> response = ofertaService.consultarOfertas(0, 10);

        assertEquals(2, response.getContent().size());
        assertEquals(2L, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertTrue(response.isFirst());
        assertTrue(response.isLast());
    }

    @Test
    @DisplayName("consultarOfertas - Debería lanzar BadRequestException si page < 0 o size <= 0")
    void testConsultarOfertasParametrosInvalidos() {
        assertThrows(BadRequestException.class, () -> ofertaService.consultarOfertas(-1, 10));
        assertThrows(BadRequestException.class, () -> ofertaService.consultarOfertas(0, 0));
    }

    @Test
    @DisplayName("consultarOfertaPorId - Debería retornar oferta existente")
    void testConsultarOfertaPorIdExitoso() {
        Oferta cat = new Oferta(1, "Periféricos", "Teclados", true);
        when(ofertaRepository.findById(1)).thenReturn(Optional.of(cat));

        Oferta resultado = ofertaService.consultarOfertaPorId(1);

        assertEquals(1, resultado.getId());
        assertEquals("Periféricos", resultado.getNombre());
    }

    @Test
    @DisplayName("consultarOfertaPorId - Debería lanzar ResourceNotFoundException si no existe")
    void testConsultarOfertaPorIdNoExiste() {
        when(ofertaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ofertaService.consultarOfertaPorId(99));
    }

    @Test
    @DisplayName("crearOferta - Debería normalizar y guardar oferta válida")
    void testCrearOfertaExitoso() {
        Oferta entrada = new Oferta(0, "  Redes  ", "  Equipos de red  ", true);
        Oferta guardada = new Oferta(1, "Redes", "Equipos de red", true);
        when(ofertaRepository.save(any(Oferta.class))).thenReturn(guardada);

        Oferta resultado = ofertaService.crearOferta(entrada);

        assertEquals(1, resultado.getId());
        assertEquals("Redes", resultado.getNombre());
        verify(ofertaRepository, times(1)).save(any(Oferta.class));
    }

    @Test
    @DisplayName("crearOferta - Debería lanzar BadRequestException si nombre es nulo o vacío")
    void testCrearOfertaInvalida() {
        assertThrows(BadRequestException.class, () -> ofertaService.crearOferta(null));
        assertThrows(BadRequestException.class, () -> ofertaService.crearOferta(new Oferta(0, "   ", "Desc", true)));
    }

    @Test
    @DisplayName("actualizarOferta - Debería actualizar oferta existente")
    void testActualizarOfertaExitoso() {
        Oferta entrada = new Oferta(0, "Audio Pro", "Estudio", false);
        when(ofertaRepository.existsById(1)).thenReturn(true);
        when(ofertaRepository.update(any(Oferta.class))).thenReturn(1);

        Oferta resultado = ofertaService.actualizarOferta(1, entrada);

        assertEquals(1, resultado.getId());
        assertEquals("Audio Pro", resultado.getNombre());
        assertFalse(resultado.isEstado());
    }

    @Test
    @DisplayName("actualizarOferta - Debería lanzar ResourceNotFoundException si ID no existe")
    void testActualizarOfertaNoExiste() {
        Oferta entrada = new Oferta(0, "Audio Pro", "Estudio", true);
        when(ofertaRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> ofertaService.actualizarOferta(99, entrada));
    }

    @Test
    @DisplayName("eliminarOferta - Debería eliminar oferta existente y reordenar IDs posteriores")
    void testEliminarOfertaExitoso() {
        when(ofertaRepository.existsById(1)).thenReturn(true);
        when(ofertaRepository.deleteById(1)).thenReturn(1);

        assertDoesNotThrow(() -> ofertaService.eliminarOferta(1));
        verify(ofertaRepository, times(1)).deleteById(1);
        verify(ofertaRepository, times(1)).reordenarIdsDespuesDeEliminar(1);
    }

    @Test
    @DisplayName("eliminarOferta - Debería lanzar ResourceNotFoundException si ID no existe")
    void testEliminarOfertaNoExiste() {
        when(ofertaRepository.existsById(99)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> ofertaService.eliminarOferta(99));
        verify(ofertaRepository, never()).reordenarIdsDespuesDeEliminar(anyInt());
    }
}
