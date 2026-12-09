package com.microservicioHSest.api.controller;

import com.microservicioHSest.api.dto.ApiResponse;
import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.exception.ResourceNotFoundException;
import com.microservicioHSest.api.model.Oferta;
import com.microservicioHSest.api.service.OfertaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ofertas")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class OfertaController {

    private static final Logger logger = LoggerFactory.getLogger(OfertaController.class);

    private final OfertaService ofertaService;

    public OfertaController(OfertaService ofertaService) {
        this.ofertaService = ofertaService;
    }

    /**
     * Endpoint para consultar ofertas con paginación.
     *
     * @param page Número de página (base 0, por defecto 0)
     * @param size Cantidad de elementos por página (por defecto 10)
     * @return ResponseEntity con ApiResponse conteniendo la lista paginada y metadatos
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Oferta>>> consultarOfertas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Recibida petición GET /api/ofertas?page={}&size={}", page, size);

        try {
            PageResponse<Oferta> resultado = ofertaService.consultarOfertas(page, size);
            logger.info("Consulta de ofertas realizada con éxito para la página {} y tamaño {}", page, size);
            return ResponseEntity.ok(ApiResponse.success("Consulta de ofertas realizada exitosamente", resultado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en consultarOfertas: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en consultarOfertas: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al procesar la consulta de ofertas: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para consultar una oferta por su ID.
     *
     * @param id Identificador numérico de la oferta
     * @return ResponseEntity con ApiResponse conteniendo la oferta encontrada
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Oferta>> consultarOfertaPorId(@PathVariable int id) {
        logger.info("Recibida petición GET /api/ofertas/{}", id);

        try {
            Oferta oferta = ofertaService.consultarOfertaPorId(id);
            logger.info("Oferta con ID {} consultada exitosamente", id);
            return ResponseEntity.ok(ApiResponse.success("Oferta encontrada exitosamente", oferta));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en consultarOfertaPorId con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (ResourceNotFoundException e) {
            logger.warn("Error 404 Not Found en consultarOfertaPorId con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en consultarOfertaPorId con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al consultar la oferta con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Endpoint para crear una nueva oferta.
     *
     * @param oferta Datos de la oferta a crear
     * @return ResponseEntity con ApiResponse conteniendo la oferta creada
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Oferta>> crearOferta(@RequestBody Oferta oferta) {
        logger.info("Recibida petición POST /api/ofertas");

        try {
            Oferta creada = ofertaService.crearOferta(oferta);
            logger.info("Oferta creada exitosamente con ID {}", creada.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created("Oferta creada exitosamente", creada));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en crearOferta: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en crearOferta: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al crear la oferta: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para actualizar una oferta existente por su ID.
     *
     * @param id Identificador numérico de la oferta
     * @param oferta Nuevos datos de la oferta
     * @return ResponseEntity con ApiResponse conteniendo la oferta actualizada
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Oferta>> actualizarOferta(@PathVariable int id, @RequestBody Oferta oferta) {
        logger.info("Recibida petición PUT /api/ofertas/{}", id);

        try {
            Oferta actualizada = ofertaService.actualizarOferta(id, oferta);
            logger.info("Oferta con ID {} actualizada exitosamente", id);
            return ResponseEntity.ok(ApiResponse.success("Oferta con ID " + id + " actualizada exitosamente", actualizada));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en actualizarOferta con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (ResourceNotFoundException e) {
            logger.warn("Error 404 Not Found en actualizarOferta con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en actualizarOferta con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al actualizar la oferta con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Endpoint para eliminar una oferta por su ID.
     *
     * @param id Identificador numérico de la oferta
     * @return ResponseEntity con ApiResponse indicando el resultado de la eliminación
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarOferta(@PathVariable int id) {
        logger.info("Recibida petición DELETE /api/ofertas/{}", id);

        try {
            ofertaService.eliminarOferta(id);
            logger.info("Oferta con ID {} eliminada exitosamente desde el controlador", id);
            return ResponseEntity.ok(ApiResponse.success("Oferta con ID " + id + " eliminada exitosamente", null));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en eliminarOferta con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (ResourceNotFoundException e) {
            logger.warn("Error 404 Not Found en eliminarOferta con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en eliminarOferta con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al eliminar la oferta con ID " + id + ": " + e.getMessage()));
        }
    }
}
