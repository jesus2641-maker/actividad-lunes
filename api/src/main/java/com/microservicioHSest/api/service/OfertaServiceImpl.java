package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.exception.ResourceNotFoundException;
import com.microservicioHSest.api.model.Oferta;
import com.microservicioHSest.api.repository.OfertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OfertaServiceImpl implements OfertaService {

    private static final Logger logger = LoggerFactory.getLogger(OfertaServiceImpl.class);

    private final OfertaRepository ofertaRepository;

    public OfertaServiceImpl(OfertaRepository ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    @Override
    public PageResponse<Oferta> consultarOfertas(int page, int size) {
        logger.info("Iniciando consulta paginada de ofertas - Página: {}, Tamaño: {}", page, size);

        if (page < 0) {
            logger.warn("Parámetro inválido: página negativa ({})", page);
            throw new BadRequestException("El número de página no puede ser menor a 0.");
        }

        if (size <= 0) {
            logger.warn("Parámetro inválido: tamaño menor o igual a cero ({})", size);
            throw new BadRequestException("El tamaño de página debe ser un número mayor a 0.");
        }

        try {
            List<Oferta> ofertas = ofertaRepository.findAll(page, size);
            long total = ofertaRepository.count();

            logger.info("Consulta paginada exitosa. Se encontraron {} ofertas de un total de {}.", ofertas.size(), total);
            return new PageResponse<>(ofertas, page, size, total);
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al consultar ofertas paginadas: {}", e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al consultar las ofertas: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al consultar ofertas paginadas: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al consultar las ofertas.", e);
        }
    }

    @Override
    public Oferta consultarOfertaPorId(int id) {
        logger.info("Iniciando consulta de la oferta con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID de la oferta debe ser un entero positivo mayor a 0.");
        }

        try {
            return ofertaRepository.findById(id)
                    .orElseThrow(() -> {
                        logger.warn("No se encontró ninguna oferta con el ID: {}", id);
                        return new ResourceNotFoundException("No existe ninguna oferta con el ID " + id + ".");
                    });
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al consultar la oferta con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al consultar la oferta: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al consultar la oferta con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al consultar la oferta.", e);
        }
    }

    @Override
    public Oferta crearOferta(Oferta oferta) {
        logger.info("Iniciando creación de oferta");
        validarOferta(oferta);
        normalizarOferta(oferta);

        try {
            Oferta creada = ofertaRepository.save(oferta);
            logger.info("Oferta creada exitosamente con ID: {}", creada.getId());
            return creada;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al crear la oferta: {}", e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al crear la oferta: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al crear la oferta: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al crear la oferta.", e);
        }
    }

    @Override
    public Oferta actualizarOferta(int id, Oferta oferta) {
        logger.info("Iniciando actualización para la oferta con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID de la oferta debe ser un entero positivo mayor a 0.");
        }
        validarOferta(oferta);
        normalizarOferta(oferta);

        try {
            boolean existe = ofertaRepository.existsById(id);
            if (!existe) {
                logger.warn("Intento de actualizar oferta inexistente con ID: {}", id);
                throw new ResourceNotFoundException("No se puede actualizar la oferta: No existe ninguna oferta con el ID " + id + ".");
            }

            oferta.setId(id);
            int filasAfectadas = ofertaRepository.update(oferta);
            if (filasAfectadas > 0) {
                logger.info("Oferta con ID {} actualizada exitosamente.", id);
                return oferta;
            } else {
                logger.warn("No se pudo actualizar la oferta con ID {}, no se afectaron filas.", id);
                throw new BadRequestException("No fue posible actualizar la oferta con ID " + id + ".");
            }
        } catch (BadRequestException | ResourceNotFoundException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al actualizar la oferta con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al actualizar la oferta: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar la oferta con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al actualizar la oferta.", e);
        }
    }

    @Override
    @Transactional
    public void eliminarOferta(int id) {
        logger.info("Iniciando proceso de eliminación para la oferta con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID de la oferta debe ser un entero positivo mayor a 0.");
        }

        try {
            boolean existe = ofertaRepository.existsById(id);
            if (!existe) {
                logger.warn("Intento de eliminar oferta inexistente con ID: {}", id);
                throw new ResourceNotFoundException("No se puede eliminar la oferta: No existe ninguna oferta con el ID " + id + ".");
            }

            int filasAfectadas = ofertaRepository.deleteById(id);
            if (filasAfectadas > 0) {
                ofertaRepository.reordenarIdsDespuesDeEliminar(id);
                logger.info("Oferta con ID {} eliminada y IDs posteriores reordenados exitosamente.", id);
            } else {
                logger.warn("No se pudo eliminar la oferta con ID {}, no se afectaron filas.", id);
                throw new BadRequestException("No fue posible eliminar la oferta con ID " + id + ".");
            }
        } catch (BadRequestException | ResourceNotFoundException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al eliminar la oferta con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al eliminar la oferta: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar la oferta con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al eliminar la oferta.", e);
        }
    }

    private void validarOferta(Oferta oferta) {
        if (oferta == null) {
            throw new BadRequestException("Los datos de la oferta son obligatorios.");
        }
        if (oferta.getNombre() == null || oferta.getNombre().trim().isEmpty()) {
            throw new BadRequestException("El nombre de la oferta es obligatorio.");
        }
        if (oferta.getNombre().trim().length() > 150) {
            throw new BadRequestException("El nombre de la oferta no puede superar los 150 caracteres.");
        }
        if (oferta.getDescripcion() != null && oferta.getDescripcion().trim().length() > 255) {
            throw new BadRequestException("La descripción de la oferta no puede superar los 255 caracteres.");
        }
    }

    private void normalizarOferta(Oferta oferta) {
        oferta.setNombre(oferta.getNombre().trim());
        if (oferta.getDescripcion() != null) {
            String desc = oferta.getDescripcion().trim();
            oferta.setDescripcion(desc.isEmpty() ? null : desc);
        }
    }
}
