package com.microservicioHSest.api.repository;

import com.microservicioHSest.api.model.Oferta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class OfertaRepositoryImpl implements OfertaRepository {

    private static final Logger logger = LoggerFactory.getLogger(OfertaRepositoryImpl.class);

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Oferta> rowMapper = (rs, rowNum) -> new Oferta(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getBoolean("estado")
    );

    public OfertaRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Oferta> findAll(int page, int size) {
        int offset = page * size;
        String sql = "SELECT id, nombre, descripcion, estado FROM oferta ORDER BY id ASC LIMIT ? OFFSET ?";
        logger.debug("Ejecutando SQL findAll: {} con LIMIT={} OFFSET={}", sql, size, offset);
        return jdbcTemplate.query(sql, rowMapper, size, offset);
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM oferta";
        logger.debug("Ejecutando SQL count: {}", sql);
        Long total = jdbcTemplate.queryForObject(sql, Long.class);
        return (total != null) ? total : 0L;
    }

    @Override
    public Optional<Oferta> findById(int id) {
        String sql = "SELECT id, nombre, descripcion, estado FROM oferta WHERE id = ?";
        logger.debug("Ejecutando SQL findById: {} con id={}", sql, id);
        try {
            Oferta oferta = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(oferta);
        } catch (EmptyResultDataAccessException e) {
            logger.debug("No se encontró oferta con id={}", id);
            return Optional.empty();
        }
    }

    @Override
    public boolean existsById(int id) {
        String sql = "SELECT COUNT(*) FROM oferta WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public Oferta save(Oferta oferta) {
        String sql = "INSERT INTO oferta (nombre, descripcion, estado) VALUES (?, ?, ?)";
        logger.debug("Ejecutando SQL save: {} con nombre={}", sql, oferta.getNombre());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, oferta.getNombre());
            ps.setString(2, oferta.getDescripcion());
            ps.setBoolean(3, oferta.isEstado());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            oferta.setId(keyHolder.getKey().intValue());
        }
        return oferta;
    }

    @Override
    public int update(Oferta oferta) {
        String sql = "UPDATE oferta SET nombre = ?, descripcion = ?, estado = ? WHERE id = ?";
        logger.debug("Ejecutando SQL update: {} con id={}", sql, oferta.getId());
        return jdbcTemplate.update(sql,
                oferta.getNombre(),
                oferta.getDescripcion(),
                oferta.isEstado(),
                oferta.getId());
    }

    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM oferta WHERE id = ?";
        logger.debug("Ejecutando SQL deleteById: {} con id={}", sql, id);
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public void reordenarIdsDespuesDeEliminar(int idEliminado) {
        String updateSql = "UPDATE oferta SET id = id - 1 WHERE id > ? ORDER BY id ASC";
        logger.debug("Ejecutando SQL reordenar IDs posteriores a id={}: {}", idEliminado, updateSql);
        jdbcTemplate.update(updateSql, idEliminado);

        Long maxId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) FROM oferta", Long.class);
        long siguienteId = (maxId != null ? maxId : 0L) + 1L;
        logger.debug("Reiniciando AUTO_INCREMENT de oferta a {}", siguienteId);
        jdbcTemplate.execute("ALTER TABLE oferta AUTO_INCREMENT = " + siguienteId);
    }
}
