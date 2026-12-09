-- ===================================================================
-- Script de Creación de Base de Datos y Tabla de Ofertas
-- Proyecto: microservicioHSest - api-ofertas
-- Motor: MySQL 8.x / MariaDB
-- Puerto: 3306 | Usuario: root | Password: (según configuración local)
-- ===================================================================

-- 1. Creación de la base de datos si no existe
CREATE DATABASE IF NOT EXISTS microservicio_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE microservicio_db;

-- 2. Creación de la tabla oferta según com.microservicioHSest.api.model.Oferta
CREATE TABLE IF NOT EXISTS oferta (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único de la oferta',
    nombre VARCHAR(150) NOT NULL COMMENT 'Nombre de la oferta',
    descripcion VARCHAR(255) NULL COMMENT 'Descripción detallada de la oferta',
    estado BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Estado de la oferta (true: activa, false: inactiva)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Inserción de datos iniciales para pruebas de consulta y paginación
INSERT INTO oferta (nombre, descripcion, estado) VALUES
('Black Friday Tecnología', 'Descuentos de hasta 40% en laptops, monitores y componentes PC', TRUE),
('Oferta de Temporada Periféricos', 'Teclados mecánicos y mouse inalámbricos con 25% de descuento', TRUE),
('Combo Audio Gaming', 'Auriculares y micrófonos en paquete con precio especial', TRUE),
('Almacenamiento a Mitad de Precio', 'Discos SSD NVMe y memorias USB con 50% de descuento por tiempo limitado', TRUE),
('Liquidación Mobiliario', 'Sillas ergonómicas y escritorios con descuentos de cierre de inventario', TRUE),
('Kit Streaming Creador', 'Webcam Full HD y capturadora de video en oferta de lanzamiento', TRUE),
('Pack Redes Hogar', 'Router Wi-Fi 6 y switch gigabit con envío gratis', TRUE),
('Oferta Cables y Adaptadores 2x1', 'Lleva dos hubs USB-C y paga uno', TRUE),
('Promoción Antigua Descontinuada', 'Ofertas vencidas que ya no están disponibles', FALSE),
('Protección Energética Promo', 'UPS y reguladores de voltaje con 15% de descuento', TRUE);
