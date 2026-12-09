package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.model.Oferta;

public interface OfertaService {
    PageResponse<Oferta> consultarOfertas(int page, int size);
    Oferta consultarOfertaPorId(int id);
    Oferta crearOferta(Oferta oferta);
    Oferta actualizarOferta(int id, Oferta oferta);
    void eliminarOferta(int id);
}
