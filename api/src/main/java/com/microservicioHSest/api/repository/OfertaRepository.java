package com.microservicioHSest.api.repository;

import com.microservicioHSest.api.model.Oferta;

import java.util.List;
import java.util.Optional;

public interface OfertaRepository {
    List<Oferta> findAll(int page, int size);
    long count();
    Optional<Oferta> findById(int id);
    boolean existsById(int id);
    Oferta save(Oferta oferta);
    int update(Oferta oferta);
    int deleteById(int id);
    void reordenarIdsDespuesDeEliminar(int idEliminado);
}
