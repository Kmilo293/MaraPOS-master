-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 12-07-2025 a las 11:11:05
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `marapos`
--

DELIMITER $$
--
-- Procedimientos
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `DiscountLots` (IN `p_id_producto` VARCHAR(13), IN `p_cantidad` INT)   DiscountLots:BEGIN
    DECLARE cantidad_restante INT DEFAULT 0;
    DECLARE lote_id INT DEFAULT NULL;
    DECLARE cantidad_lote INT DEFAULT 0;
    DECLARE done INT DEFAULT 0;
	DECLARE cantidad_disponible INT DEFAULT 0;

    -- Cursor para seleccionar el lote menos reciente
    DECLARE cur CURSOR FOR 
    SELECT Id, Cantidad FROM lotes WHERE IdProductos = p_id_producto AND Eliminacion = 0 ORDER BY FechaIngreso ASC;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
	
    IF done = 1 THEN
        CLOSE cur;
        UPDATE productos SET status=2 WHERE id= p_id_producto;
    	LEAVE DiscountLots;
    END IF;
	
    UPDATE trigger_control SET active = 1 WHERE id = 1;

    OPEN cur;
	
    SELECT Cantidad INTO cantidad_disponible FROM view_productos WHERE id= p_id_producto;
    
    process_loop: WHILE (p_cantidad > 0 AND done = 0) DO
        FETCH cur INTO lote_id, cantidad_lote;

        IF done = 1 THEN
            LEAVE process_loop;
        END IF;

        IF cantidad_lote >= p_cantidad THEN
            SET cantidad_restante = cantidad_lote - p_cantidad;
            SET p_cantidad = 0;
        ELSE
            SET cantidad_restante = 0;
            SET p_cantidad = p_cantidad - cantidad_lote;
        END IF;

        UPDATE lotes 
        SET Cantidad = cantidad_restante
        WHERE Id = lote_id;

        IF cantidad_restante = 0 THEN
            DELETE FROM lotes WHERE Id = lote_id;
        END IF;
    END WHILE;
    
    if p_cantidad< cantidad_disponible THEN
    	UPDATE productos SET Status=0 WHERE id= p_id_producto;
    ELSEIF p_cantidad = cantidad_disponible THEN
    	UPDATE productos SET Status=1 WHERE id= p_id_producto;
    ELSEIF p_cantidad > cantidad_disponible THEN
    	UPDATE productos SET Status=2 WHERE id= p_id_producto;
    END IF;
    
    
    CLOSE cur;

    UPDATE trigger_control SET active = 0 WHERE id = 1;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertBuysAndGetID` (IN `pMonto` DECIMAL(10,2), IN `pCantidadProducto` INT(6), IN `pCantidadLotes` INT(4), IN `pIdProveedores` INT(8), IN `pIdProductos` VARCHAR(13), OUT `pID` INT(8))   BEGIN
    START TRANSACTION;  -- Se agregó el punto y coma
        INSERT INTO compras(Monto, CantidadProducto, CantidadLotes, FechaHora, IdProveedores, IdProductos) 
        VALUES (pMonto, pCantidadProducto, pCantidadLotes, NOW(), pIdProveedores, pIdProductos); 
        SET pID = LAST_INSERT_ID();
    COMMIT;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertClientAndGetId` (IN `pTipoDocumento` VARCHAR(50), IN `pNumeroDocumento` VARCHAR(50), IN `pNombres` VARCHAR(100), IN `pApellidos` VARCHAR(100), IN `pTelefono` VARCHAR(20), IN `pDireccion` VARCHAR(150), IN `pIdUsuarios` INT, OUT `pClientId` INT)   BEGIN
	START TRANSACTION;
    -- Inserta el nuevo cliente en la tabla "clientes"
    INSERT INTO clientes (TipoDocumento, NumeroDocumento, Nombres, Apellidos, Telefono, Direccion, IdUsuarios)
    VALUES (pTipoDocumento, pNumeroDocumento, pNombres, pApellidos, pTelefono, pDireccion, pIdUsuarios);

    -- Retorna el ID autogenerado del nuevo registro
    SET pClientId = LAST_INSERT_ID();
    COMMIT;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `InsertSellAndGetID` (OUT `pSellID` INT(16), IN `pIdClient` INT(9), IN `pIdUser` INT(5))   BEGIN

	START TRANSACTION;
    -- Inserta el registro en la tabla de ventas (o "sell") y guarda la fecha/hora actual
    INSERT INTO nota_catalogo (IdClientes, Fecha, IdUsuarios)
    VALUES (pIdClient, NOW(), pIdUser);
    
    -- Obtiene el último ID generado y lo asigna a la variable de salida
    SET pSellID = LAST_INSERT_ID();
    
    COMMIT;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `auditoria`
--

CREATE TABLE `auditoria` (
  `Id` int(20) NOT NULL,
  `TablaAfectada` varchar(50) NOT NULL,
  `Operacion` varchar(20) NOT NULL,
  `FechaHora` datetime NOT NULL,
  `Detalles` varchar(100) NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `auditoria`
--

INSERT INTO `auditoria` (`Id`, `TablaAfectada`, `Operacion`, `FechaHora`, `Detalles`, `IdUsuarios`) VALUES
(199, 'Usuarios', 'Actualizacion', '2025-07-02 04:12:27', 'Se actualizo el usuario con nombre: Cajero', 1),
(200, 'Usuarios', 'Actualizacion', '2025-07-02 04:19:31', 'Se actualizo el usuario con nombre: Encargado', 1),
(201, 'Usuarios', 'Actualizacion', '2025-07-02 04:19:40', 'Se actualizo el usuario con nombre: Cajero', 1),
(202, 'Usuarios', 'Actualizacion', '2025-07-02 04:19:49', 'Se actualizo el usuario con nombre: Encargado', 1),
(203, 'Usuarios', 'Actualizacion', '2025-07-02 04:19:53', 'Se actualizo el usuario con nombre: Cajero', 1),
(204, 'Usuarios', 'Actualizacion', '2025-07-02 04:19:57', 'Se actualizo el usuario con nombre: Cajero', 1),
(205, 'Usuarios', 'Actualizacion', '2025-07-02 04:20:03', 'Se actualizo el usuario con nombre: Cajero', 1),
(206, 'Proveedores', 'Inserción', '2025-07-02 04:25:34', 'Se introdujo un Proveedor con nombre: Pepsi CO', 1),
(207, 'Proveedores_Productos', 'Inserción', '2025-07-02 04:25:45', 'Se agrego al Proveedor: 87862119507220', 1),
(208, 'Proveedores_Productos', 'Inserción', '2025-07-02 04:26:05', 'Se agrego al Proveedor: 81234567890123', 1),
(209, 'Lotes', 'Inserción', '2025-07-02 04:26:39', 'Se introdujo un lote del producto: P', 1),
(210, 'Lotes', 'Inserción', '2025-07-02 04:26:39', 'Se introdujo un lote del producto: P', 1),
(211, 'Lotes', 'Inserción', '2025-07-02 04:26:39', 'Se introdujo un lote del producto: P', 1),
(212, 'Nota_Catalogo', 'Inserción', '2025-07-02 04:58:19', 'Se agrego una venta del cliente: V-30757664', 1),
(213, 'Nota_Catalogo', 'Inserción', '2025-07-02 04:59:03', 'Se agrego una venta del cliente: V-30757664', 1),
(214, 'Nota_Catalogo', 'Inserción', '2025-07-02 05:07:01', 'Se agrego una venta del cliente: V-30757664', 1),
(215, 'Nota_Catalogo', 'Inserción', '2025-07-02 05:07:25', 'Se agrego una venta del cliente: V-30757664', 1),
(216, 'Proveedores', 'Inserción', '2025-07-03 15:35:12', 'Se introdujo un Proveedor con nombre: Kmilo', 1),
(217, 'Proveedores_Productos', 'Inserción', '2025-07-03 15:35:22', 'Se agrego al Proveedor: 97862119507220', 1),
(218, 'Proveedores_Productos', 'Inserción', '2025-07-03 15:35:24', 'Se agrego al Proveedor: 91234567890123', 1),
(219, 'Lotes', 'Eliminación', '2025-07-03 15:35:34', 'Se eliminó un proveedor de nombre: Kmilo', 1),
(220, 'Lotes', 'Eliminación', '2025-07-06 20:58:09', 'Se eliminó un proveedor de nombre: Pepsi CO', 1),
(221, 'Usuarios', 'Actualizacion', '2025-07-07 00:57:11', 'Se actualizo el usuario con nombre: Admin', 1),
(222, 'Usuarios', 'Actualizacion', '2025-07-07 01:23:13', 'Se actualizo el usuario con nombre: Admin', 1),
(223, 'Usuarios', 'Actualizacion', '2025-07-07 01:26:07', 'Se actualizo el usuario con nombre: Encargado', 1),
(224, 'Usuarios', 'Actualizacion', '2025-07-07 01:26:25', 'Se actualizo el usuario con nombre: Cajero', 1),
(225, 'Usuarios', 'Actualizacion', '2025-07-07 01:26:49', 'Se actualizo el usuario con nombre: Cajero', 1),
(226, 'Usuarios', 'Actualizacion', '2025-07-07 01:27:09', 'Se actualizo el usuario con nombre: Cajero', 1),
(227, 'Usuarios', 'Inserción', '2025-07-07 02:22:27', '0', 1),
(228, 'Clientes', 'Actualización', '2025-07-07 02:23:46', 'Se actualizo al cliente: V', 1),
(229, 'Usuarios', 'Actualizacion', '2025-07-07 02:25:59', 'Se actualizo el usuario con nombre: Angel', 23),
(230, 'Usuarios', 'Inserción', '2025-07-09 03:01:28', '0', 1),
(231, 'Usuarios', 'Actualizacion', '2025-07-10 19:39:38', 'Se actualizo el usuario con nombre: Admin', 1),
(232, 'Usuarios', 'Actualizacion', '2025-07-10 19:41:46', 'Se actualizo el usuario con nombre: Admin', 1),
(233, 'Proveedores', 'Inserción', '2025-07-10 19:43:30', 'Se introdujo un Proveedor con nombre: Pepsi CO', 1),
(234, 'Proveedores', 'Inserción', '2025-07-10 19:53:08', 'Se introdujo un Proveedor con nombre: AgroIsleña', 1),
(235, 'Nota_Catalogo', 'Inserción', '2025-07-10 20:03:06', 'Se agrego una venta del cliente: V-30757664', 1),
(236, 'Nota_Catalogo', 'Inserción', '2025-07-10 20:03:22', 'Se agrego una venta del cliente: V-30757664', 1),
(237, 'Proveedores_Productos', 'Inserción', '2025-07-10 20:08:20', 'Se agrego al Proveedor: 117862119507220', 1),
(238, 'Proveedores_Productos', 'Inserción', '2025-07-10 20:08:25', 'Se agrego al Proveedor: 111234567890123', 1),
(239, 'Lotes', 'Inserción', '2025-07-10 20:09:18', 'Se introdujo un lote del producto: Robin Hood Lomitos de atun en aceite', 1),
(240, 'Lotes', 'Inserción', '2025-07-10 20:09:18', 'Se introdujo un lote del producto: Robin Hood Lomitos de atun en aceite', 1),
(241, 'Lotes', 'Inserción', '2025-07-10 20:09:18', 'Se introdujo un lote del producto: Robin Hood Lomitos de atun en aceite', 1),
(242, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:24', 'Se agrego una venta del cliente: V-30757664', 1),
(243, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:26', 'Se agrego una venta del cliente: V-30757664', 1),
(244, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:56', 'Se agrego una venta del cliente: V-30757664', 1),
(245, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:58', 'Se agrego una venta del cliente: V-30757664', 1),
(246, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:59', 'Se agrego una venta del cliente: V-30757664', 1),
(247, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:59', 'Se agrego una venta del cliente: V-30757664', 1),
(248, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:59', 'Se agrego una venta del cliente: V-30757664', 1),
(249, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:17:59', 'Se agrego una venta del cliente: V-30757664', 1),
(250, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:18:00', 'Se agrego una venta del cliente: V-30757664', 1),
(251, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:19:17', 'Se agrego una venta del cliente: V-30757664', 1),
(252, 'Lotes', 'Inserción', '2025-07-12 04:29:08', 'Se introdujo un lote del producto: P', 1),
(253, 'Lotes', 'Inserción', '2025-07-12 04:29:08', 'Se introdujo un lote del producto: P', 1),
(254, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:37:11', 'Se agrego una venta del cliente: V-30757664', 22),
(255, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:40:48', 'Se agrego una venta del cliente: V-30757664', 22),
(256, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:42:27', 'Se agrego una venta del cliente: V-30757664', 22),
(257, 'Nota_Catalogo', 'Inserción', '2025-07-12 04:53:20', 'Se agrego una venta del cliente: V-30757664', 22);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria`
--

CREATE TABLE `categoria` (
  `Id` int(2) NOT NULL,
  `Nombre` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria`
--

INSERT INTO `categoria` (`Id`, `Nombre`) VALUES
(1, 'Alimentos'),
(2, 'Bebidas'),
(3, 'Bebidas alcohol'),
(4, 'Snacks'),
(5, 'Enlatados');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `clientes`
--

CREATE TABLE `clientes` (
  `Id` int(9) NOT NULL,
  `TipoDocumento` enum('V','P') NOT NULL,
  `NumeroDocumento` varchar(10) NOT NULL,
  `Nombres` varchar(100) NOT NULL,
  `Apellidos` varchar(100) NOT NULL,
  `Telefono` varchar(12) NOT NULL,
  `Direccion` varchar(200) NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `clientes`
--

INSERT INTO `clientes` (`Id`, `TipoDocumento`, `NumeroDocumento`, `Nombres`, `Apellidos`, `Telefono`, `Direccion`, `IdUsuarios`) VALUES
(1, 'V', '30757664', 'Angel Camilo', 'Mora Amaya', '0412-5148799', 'Sector Paraiso', 1),
(11, 'V', '12100114', 'Angel Alberto', 'Mora Carrillo', '0412-5148799', 'Maracaibo', 1);

--
-- Disparadores `clientes`
--
DELIMITER $$
CREATE TRIGGER `Insert_Clientes` AFTER INSERT ON `clientes` FOR EACH ROW BEGIN
	INSERT INTO auditoria(TablaAfectada,Operacion, FechaHora, Detalles, IdUsuarios) VALUES ("Clientes", "Inserción", NOW(), CONCAT("Se insertó un cliente con Documento de identidad: ", NEW.TipoDocumento, "-", NEW.NumeroDocumento), NEW.IdUsuarios);
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Update_Clientes` AFTER UPDATE ON `clientes` FOR EACH ROW BEGIN
	INSERT INTO auditoria(TablaAfectada,Operacion, FechaHora, Detalles, IdUsuarios) VALUES ("Clientes", "Actualización", NOW(), CONCAT("Se actualizo al cliente: ", NEW.TipoDocumento), NEW.IdUsuarios);
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `compras`
--

CREATE TABLE `compras` (
  `Id` int(8) NOT NULL,
  `Monto` decimal(10,2) NOT NULL,
  `CantidadProducto` int(6) NOT NULL,
  `CantidadLotes` int(4) NOT NULL,
  `FechaHora` datetime NOT NULL,
  `IdProveedores` int(8) DEFAULT NULL,
  `IdProductos` varchar(13) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `compras`
--

INSERT INTO `compras` (`Id`, `Monto`, `CantidadProducto`, `CantidadLotes`, `FechaHora`, `IdProveedores`, `IdProductos`) VALUES
(4, 600.00, 100, 3, '2025-06-06 02:40:58', NULL, '1234567890123'),
(5, 23.00, 1, 1, '2025-06-30 04:39:51', NULL, '1234567890123'),
(6, 1000.00, 50, 3, '2025-07-02 04:26:39', NULL, '1234567890123'),
(7, 300.00, 20, 3, '2025-07-10 20:09:18', 11, '7862119507220'),
(8, 324.00, 3, 2, '2025-07-12 04:29:08', 11, '1234567890123');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `lotes`
--

CREATE TABLE `lotes` (
  `Id` int(8) NOT NULL,
  `Cantidad` int(6) NOT NULL,
  `FechaIngreso` datetime NOT NULL,
  `FechaExpiracion` date NOT NULL,
  `Eliminacion` tinyint(1) NOT NULL,
  `IdProductos` varchar(13) NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL,
  `IdCompras` int(8) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `lotes`
--

INSERT INTO `lotes` (`Id`, `Cantidad`, `FechaIngreso`, `FechaExpiracion`, `Eliminacion`, `IdProductos`, `IdUsuarios`, `IdCompras`) VALUES
(16, 32, '2025-07-02 04:26:39', '2025-07-10', 0, '1234567890123', 1, 6),
(17, 50, '2025-07-02 04:26:39', '2025-07-10', 0, '1234567890123', 1, 6),
(18, 50, '2025-07-02 04:26:39', '2025-07-10', 0, '1234567890123', 1, 6),
(19, 19, '2025-07-10 20:09:18', '2025-07-24', 0, '7862119507220', 1, 7),
(20, 20, '2025-07-10 20:09:18', '2025-07-24', 0, '7862119507220', 1, 7),
(21, 20, '2025-07-10 20:09:18', '2025-07-24', 0, '7862119507220', 1, 7),
(22, 3, '2025-07-12 04:29:08', '2025-07-23', 0, '1234567890123', 1, 8),
(23, 3, '2025-07-12 04:29:08', '2025-07-23', 0, '1234567890123', 1, 8);

--
-- Disparadores `lotes`
--
DELIMITER $$
CREATE TRIGGER `Delete_Lotes` BEFORE DELETE ON `lotes` FOR EACH ROW Delete_lotes:BEGIN

	IF (SELECT active FROM trigger_control WHERE id = 1) = 1 THEN
        LEAVE Delete_lotes;
    END IF;

	IF OLD.Cantidad = (SELECT SUM(Cantidad) FROM lotes WHERE IdProductos= OLD.IdProductos GROUP BY IdProductos) THEN
    
    	UPDATE trigger_control SET active=1 WHERE id=1;
        
    	UPDATE productos SET Status=1 WHERE id= OLD.IdProductos;
        
    	UPDATE trigger_control SET active=0 WHERE id=1;
    END IF;
    
	INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Lotes", "Eliminación", NOW(), CONCAT("Se eliminó un lote del id: ", OLD.Id), OLD.IdUsuarios);

END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Insert_Lotes` AFTER INSERT ON `lotes` FOR EACH ROW BEGIN
	DECLARE Producto VARCHAR(200);
	SELECT Nombre INTO Producto FROM productos WHERE Id= NEW.IdProductos;
	
    UPDATE trigger_control SET active= 1 WHERE id=1;
    
    UPDATE productos SET Status=0 WHERE id= NEW.IdProductos;
    
    UPDATE trigger_control SET active= 0 WHERE id=1;

	INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Lotes", "Inserción", NOW(), CONCAT("Se introdujo un lote del producto: ", Producto), NEW.IdUsuarios);

END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Update_Lotes` AFTER UPDATE ON `lotes` FOR EACH ROW Update_Lotes:BEGIN
	
	IF (SELECT active FROM trigger_control WHERE id = 1) = 1 THEN
        LEAVE Update_Lotes;
    END IF;

	IF (NEW.Cantidad=0) THEN 
    	UPDATE trigger_control SET active=1 WHERE id=1;
    	DELETE FROM lotes WHERE Id = NEW.Id;
        UPDATE trigger_control SET active=0 WHERE id=1;
        LEAVE Update_Lotes;
	END IF;
    
	IF NOT NEW.Eliminacion THEN
		INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Lotes", "Inserción", NOW(), CONCAT("Se actualizó un lote del id: ", NEW.Id), NEW.IdUsuarios);
	END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `nota_catalogo`
--

CREATE TABLE `nota_catalogo` (
  `Id` int(16) NOT NULL,
  `idClientes` int(9) NOT NULL,
  `Fecha` datetime NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `nota_catalogo`
--

INSERT INTO `nota_catalogo` (`Id`, `idClientes`, `Fecha`, `IdUsuarios`) VALUES
(45, 1, '2025-07-02 04:58:19', 1),
(46, 1, '2025-07-02 04:59:03', 1),
(47, 1, '2025-07-02 05:07:01', 1),
(48, 1, '2025-07-02 05:07:25', 1),
(49, 1, '2025-07-10 20:03:06', 1),
(50, 11, '2025-07-10 20:03:22', 1),
(52, 1, '2025-07-12 04:17:24', 1),
(53, 1, '2025-07-12 04:17:26', 1),
(54, 1, '2025-07-12 04:17:56', 1),
(55, 1, '2025-07-12 04:17:58', 1),
(56, 1, '2025-07-12 04:17:59', 1),
(57, 1, '2025-07-12 04:17:59', 1),
(58, 1, '2025-07-12 04:17:59', 1),
(59, 1, '2025-07-12 04:17:59', 1),
(60, 1, '2025-07-12 04:18:00', 1),
(61, 1, '2025-07-12 04:19:17', 1),
(66, 1, '2025-07-12 04:37:11', 22),
(67, 1, '2025-07-12 04:40:48', 22),
(68, 1, '2025-07-12 04:42:27', 22),
(69, 1, '2025-07-12 04:53:20', 22);

--
-- Disparadores `nota_catalogo`
--
DELIMITER $$
CREATE TRIGGER `Insert_Sell` AFTER INSERT ON `nota_catalogo` FOR EACH ROW BEGIN
	DECLARE tipoDocumento VARCHAR(2);
    DECLARE numeroDocumento VARCHAR(10);
	SELECT c.TipoDocumento INTO tipoDocumento FROM clientes c WHERE Id= NEW.IdClientes;
    
    SELECT c.NumeroDocumento INTO numeroDocumento FROM clientes c WHERE Id= NEW.IdClientes;

	INSERT INTO auditoria(TablaAfectada,Operacion, FechaHora, Detalles, IdUsuarios) VALUES ("Nota_Catalogo", "Inserción", NOW(), CONCAT("Se agrego una venta del cliente: ", tipoDocumento, "-",numeroDocumento), NEW.IdUsuarios);
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `Id` varchar(13) NOT NULL,
  `Nombre` varchar(200) NOT NULL,
  `PrecioVenta` decimal(10,2) NOT NULL,
  `Status` int(2) NOT NULL,
  `IdCategoria` int(2) NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`Id`, `Nombre`, `PrecioVenta`, `Status`, `IdCategoria`, `IdUsuarios`) VALUES
('1234567890123', 'P', 49.00, 0, 2, 1),
('7862119507220', 'Robin Hood Lomitos de atun en aceite', 4.00, 0, 5, 1);

--
-- Disparadores `productos`
--
DELIMITER $$
CREATE TRIGGER `Insert_Productos` AFTER INSERT ON `productos` FOR EACH ROW BEGIN

	INSERT INTO auditoria(TablaAfectada,Operacion,FechaHora,Detalles,idusuarios) VALUES("Productos", "inserción", NOW(), CONCAT("Se agrego un producto con nombre: ", NEW.Nombre), NEW.IdUsuarios);

END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Update_Productos` AFTER UPDATE ON `productos` FOR EACH ROW Update_Productos:BEGIN
	
    IF (SELECT active FROM trigger_control WHERE id = 1) = 1 THEN
        LEAVE Update_Productos;
    END IF;
    
    
	INSERT INTO auditoria(TablaAfectada,Operacion,FechaHora,Detalles,idusuarios) VALUES("Productos", "Actualización", NOW(), CONCAT("Se actualizó un producto con el Id : ", NEW.Id), NEW.IdUsuarios);

END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `producto_catalogo`
--

CREATE TABLE `producto_catalogo` (
  `Id` int(20) NOT NULL,
  `Cantidad` int(4) NOT NULL,
  `PrecioVenta` decimal(10,2) NOT NULL,
  `IdNota_Catalogo` int(16) NOT NULL,
  `IdProductos` varchar(13) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `producto_catalogo`
--

INSERT INTO `producto_catalogo` (`Id`, `Cantidad`, `PrecioVenta`, `IdNota_Catalogo`, `IdProductos`) VALUES
(33, 1, 49.00, 45, '1234567890123'),
(34, 1, 49.00, 46, '1234567890123'),
(35, 1, 49.00, 47, '1234567890123'),
(36, 1, 49.00, 48, '1234567890123'),
(37, 1, 4.00, 49, '7862119507220'),
(38, 1, 4.00, 50, '7862119507220'),
(39, 1, 49.00, 52, '1234567890123'),
(40, 1, 49.00, 53, '1234567890123'),
(41, 1, 49.00, 54, '1234567890123'),
(42, 1, 49.00, 55, '1234567890123'),
(43, 1, 49.00, 56, '1234567890123'),
(44, 1, 49.00, 57, '1234567890123'),
(45, 1, 49.00, 58, '1234567890123'),
(46, 1, 49.00, 59, '1234567890123'),
(47, 1, 49.00, 60, '1234567890123'),
(48, 1, 49.00, 61, '1234567890123'),
(49, 1, 49.00, 66, '1234567890123'),
(50, 1, 49.00, 67, '1234567890123'),
(51, 1, 49.00, 68, '1234567890123'),
(52, 1, 49.00, 69, '1234567890123'),
(53, 1, 4.00, 69, '7862119507220');

--
-- Disparadores `producto_catalogo`
--
DELIMITER $$
CREATE TRIGGER `Insert_Producto_Catalogo` BEFORE INSERT ON `producto_catalogo` FOR EACH ROW BEGIN
	CALL DiscountLots(NEW.IdProductos, NEW.Cantidad);
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `proveedores`
--

CREATE TABLE `proveedores` (
  `Id` int(8) NOT NULL,
  `Nombre` varchar(200) NOT NULL,
  `Direccion` varchar(200) NOT NULL,
  `Telefono` varchar(12) NOT NULL,
  `FechaIngreso` datetime NOT NULL,
  `Eliminacion` tinyint(1) NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `proveedores`
--

INSERT INTO `proveedores` (`Id`, `Nombre`, `Direccion`, `Telefono`, `FechaIngreso`, `Eliminacion`, `IdUsuarios`) VALUES
(10, 'Pepsi CO', 'Maracaibo', '0412-5148799', '2025-07-10 19:43:30', 1, 1),
(11, 'AgroIsleña', 'España', '3523-5235325', '2025-07-10 19:53:08', 1, 1);

--
-- Disparadores `proveedores`
--
DELIMITER $$
CREATE TRIGGER `Delete_Proveedores` BEFORE DELETE ON `proveedores` FOR EACH ROW BEGIN


INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Lotes", "Eliminación", NOW(), CONCAT("Se eliminó un proveedor de nombre: ", OLD.Nombre), OLD.IdUsuarios);

END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Insert_Proveedores` AFTER INSERT ON `proveedores` FOR EACH ROW BEGIN

	INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Proveedores", "Inserción", NOW(), CONCAT("Se introdujo un Proveedor con nombre: ", NEW.Nombre), NEW.IdUsuarios);
    
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Update_Proveedores` AFTER UPDATE ON `proveedores` FOR EACH ROW BEGIN

	IF NOT NEW.Eliminacion THEN
    
    	INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Proveedores", "Actualización", NOW(), CONCAT("Se Actualizó un proveedor de nombre: ", NEW.Nombre), NEW.IdUsuarios);
    
    END IF;

END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `proveedores_productos`
--

CREATE TABLE `proveedores_productos` (
  `IdProveedores` int(8) NOT NULL,
  `IdProductos` varchar(13) NOT NULL,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `proveedores_productos`
--

INSERT INTO `proveedores_productos` (`IdProveedores`, `IdProductos`, `IdUsuarios`) VALUES
(11, '7862119507220', 1),
(11, '1234567890123', 1);

--
-- Disparadores `proveedores_productos`
--
DELIMITER $$
CREATE TRIGGER `Delete_ProveedoresProduct` BEFORE DELETE ON `proveedores_productos` FOR EACH ROW BEGIN
	INSERT INTO auditoria(TablaAfectada,Operacion, FechaHora, Detalles, IdUsuarios) VALUES ("Proveedores_Productos", "Eliminación", NOW(), CONCAT("Se Elimino el Proveedor: ", OLD.IdProveedores, OLD.IdProductos), OLD.IdUsuarios);
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Insert_ProveedoresProduct` AFTER INSERT ON `proveedores_productos` FOR EACH ROW BEGIN
	INSERT INTO auditoria(TablaAfectada,Operacion, FechaHora, Detalles, IdUsuarios) VALUES ("Proveedores_Productos", "Inserción", NOW(), CONCAT("Se agrego al Proveedor: ", NEW.IdProveedores, NEW.IdProductos), NEW.IdUsuarios);
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `trigger_control`
--

CREATE TABLE `trigger_control` (
  `id` int(11) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `trigger_control`
--

INSERT INTO `trigger_control` (`id`, `active`) VALUES
(1, 0);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `Id` int(5) NOT NULL,
  `Username` varchar(50) NOT NULL,
  `Password` varchar(100) NOT NULL,
  `Rol` int(1) NOT NULL,
  `Personaje` varchar(100) NOT NULL,
  `Ciudad` varchar(100) NOT NULL,
  `Eliminacion` tinyint(1) NOT NULL DEFAULT 0,
  `IdUsuarios` int(5) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`Id`, `Username`, `Password`, `Rol`, `Personaje`, `Ciudad`, `Eliminacion`, `IdUsuarios`) VALUES
(1, 'Admin', '73l8gRjwLftklgfdXT+MdiMEjJwGPVMsyVxe16iYpk8=', 1, 'Rid8+BB6EWG+uge3Pb8qwfvwQa84PAyPx0f9Wr9K2xs=', 'GmrjTyINdzIcgHZeyUiHTT2TQfousD8WxCKvNo2Tb0Q=', 0, 1),
(20, 'Encargado', '73l8gRjwLftklgfdXT+MdiMEjJwGPVMsyVxe16iYpk8=', 2, '58aPddI7Qo56/Ftyq3/KDV236PB3nYnVxLibPHf06t0=', 'GmrjTyINdzIcgHZeyUiHTT2TQfousD8WxCKvNo2Tb0Q=', 0, 1),
(22, 'Cajero', '73l8gRjwLftklgfdXT+MdiMEjJwGPVMsyVxe16iYpk8=', 3, 'hZwY3s2TdNvKTY95ziHoAL6T7AZ5dMlzU+9ZB4TKJtg=', 'GmrjTyINdzIcgHZeyUiHTT2TQfousD8WxCKvNo2Tb0Q=', 0, 1),
(23, 'Angel', 'QHNwMFxo5Us9PAy4fq93lP9B+iKaRUc+wP4vbI4+pD8=', 3, 'ucWrnTgQo5TPMmfojt/lMV7uU29viu816WMSRyaXJY8=', 'GmrjTyINdzIcgHZeyUiHTT2TQfousD8WxCKvNo2Tb0Q=', 0, 23),
(24, 'A', '73l8gRjwLftklgfdXT+MdiMEjJwGPVMsyVxe16iYpk8=', 1, 'Rid8+BB6EWG+uge3Pb8qwfvwQa84PAyPx0f9Wr9K2xs=', 'GmrjTyINdzIcgHZeyUiHTT2TQfousD8WxCKvNo2Tb0Q=', 0, 1);

--
-- Disparadores `usuarios`
--
DELIMITER $$
CREATE TRIGGER `Delete_Usuarios` BEFORE DELETE ON `usuarios` FOR EACH ROW BEGIN

	INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Usuarios", "Eliminación", NOW(), CONCAT("Se eliminó el usuario con nombre: ", OLD.Username), OLD.IdUsuarios);

END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Insert_Usuarios` AFTER INSERT ON `usuarios` FOR EACH ROW BEGIN
	INSERT INTO auditoria(TablaAfectada,Operacion, FechaHora, Detalles, IdUsuarios) VALUES ("Usuarios", "Inserción", NOW(), "Se insertó un usuario llamado: " + NEW.Username, NEW.IdUsuarios);
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `Update_Usuarios` AFTER UPDATE ON `usuarios` FOR EACH ROW BEGIN
	
	IF NOT New.Eliminacion THEN
    	INSERT INTO auditoria(TablaAfectada, Operacion, FechaHora, Detalles, IdUsuarios) VALUES("Usuarios", "Actualizacion", NOW(), CONCAT("Se actualizo el usuario con nombre: ", NEW.Username), NEW.IdUsuarios);
    
    END IF;

END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_auditoria`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_auditoria` (
`Id` int(20)
,`TablaAfectada` varchar(50)
,`Operacion` varchar(20)
,`FechaHora` datetime
,`Detalles` varchar(100)
,`Usuario` varchar(50)
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_compras`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_compras` (
`Id` int(8)
,`IdProductos` varchar(13)
,`NombreProducto` varchar(200)
,`CantidadProducto` int(6)
,`CantidadLotes` int(4)
,`Proveedor` varchar(200)
,`Monto` decimal(10,2)
,`FechaHora` datetime
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_lotes`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_lotes` (
`Id` int(8)
,`Nombre` varchar(200)
,`Cantidad` int(6)
,`Monto` decimal(10,2)
,`PrecioVenta` decimal(10,2)
,`FechaIngreso` datetime
,`FechaExpiracion` date
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_nota_catalogo`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_nota_catalogo` (
`Id` int(16)
,`Comprador` varchar(201)
,`Fecha` datetime
,`Monto` decimal(42,2)
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_nota_catalogo_ext`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_nota_catalogo_ext` (
`Id` int(16)
,`TipoDocumento` enum('V','P')
,`NumeroDocumento` varchar(10)
,`Nombres` varchar(100)
,`Apellidos` varchar(100)
,`Telefono` varchar(12)
,`Direccion` varchar(200)
,`Fecha` datetime
,`Monto` decimal(42,2)
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_productos`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_productos` (
`Id` varchar(13)
,`Nombre` varchar(200)
,`Cantidad` decimal(32,0)
,`PrecioVenta` decimal(10,2)
,`categoria` varchar(50)
,`Status` int(2)
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_producto_catalogo`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_producto_catalogo` (
`IdNota_catalogo` int(16)
,`IdProductos` varchar(13)
,`Nombre` varchar(200)
,`Cantidad` int(4)
,`PrecioVenta` decimal(10,2)
,`Fecha` datetime
);

-- --------------------------------------------------------

--
-- Estructura Stand-in para la vista `view_proveedores_productos`
-- (Véase abajo para la vista actual)
--
CREATE TABLE `view_proveedores_productos` (
`IdProveedores` int(8)
,`NombreProveedores` varchar(200)
,`NombreProductos` varchar(200)
,`IdProductos` varchar(13)
);

-- --------------------------------------------------------

--
-- Estructura para la vista `view_auditoria`
--
DROP TABLE IF EXISTS `view_auditoria`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_auditoria`  AS SELECT `a`.`Id` AS `Id`, `a`.`TablaAfectada` AS `TablaAfectada`, `a`.`Operacion` AS `Operacion`, `a`.`FechaHora` AS `FechaHora`, `a`.`Detalles` AS `Detalles`, `u`.`Username` AS `Usuario` FROM (`auditoria` `a` left join `usuarios` `u` on(`a`.`IdUsuarios` = `u`.`Id`)) ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_compras`
--
DROP TABLE IF EXISTS `view_compras`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_compras`  AS SELECT `c`.`Id` AS `Id`, `c`.`IdProductos` AS `IdProductos`, `p`.`Nombre` AS `NombreProducto`, `c`.`CantidadProducto` AS `CantidadProducto`, `c`.`CantidadLotes` AS `CantidadLotes`, `pr`.`Nombre` AS `Proveedor`, `c`.`Monto` AS `Monto`, `c`.`FechaHora` AS `FechaHora` FROM ((`compras` `c` left join `productos` `p` on(`c`.`IdProductos` = `p`.`Id`)) left join `proveedores` `pr` on(`c`.`IdProveedores` = `pr`.`Id`)) ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_lotes`
--
DROP TABLE IF EXISTS `view_lotes`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_lotes`  AS SELECT `l`.`Id` AS `Id`, `p`.`Nombre` AS `Nombre`, `l`.`Cantidad` AS `Cantidad`, `c`.`Monto` AS `Monto`, `p`.`PrecioVenta` AS `PrecioVenta`, `l`.`FechaIngreso` AS `FechaIngreso`, `l`.`FechaExpiracion` AS `FechaExpiracion` FROM ((`lotes` `l` left join `productos` `p` on(`l`.`IdProductos` = `p`.`Id`)) left join `compras` `c` on(`l`.`IdCompras` = `c`.`Id`)) ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_nota_catalogo`
--
DROP TABLE IF EXISTS `view_nota_catalogo`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_nota_catalogo`  AS SELECT `nc`.`Id` AS `Id`, concat(`c`.`Nombres`,' ',`c`.`Apellidos`) AS `Comprador`, `nc`.`Fecha` AS `Fecha`, coalesce(sum(`pc`.`Cantidad` * `pc`.`PrecioVenta`),0) AS `Monto` FROM ((`nota_catalogo` `nc` left join `clientes` `c` on(`nc`.`idClientes` = `c`.`Id`)) left join `producto_catalogo` `pc` on(`nc`.`Id` = `pc`.`IdNota_Catalogo`)) GROUP BY `nc`.`Id`, `c`.`Nombres`, `c`.`Apellidos`, `nc`.`Fecha` ORDER BY `nc`.`Id` ASC ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_nota_catalogo_ext`
--
DROP TABLE IF EXISTS `view_nota_catalogo_ext`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_nota_catalogo_ext`  AS SELECT `nc`.`Id` AS `Id`, `c`.`TipoDocumento` AS `TipoDocumento`, `c`.`NumeroDocumento` AS `NumeroDocumento`, `c`.`Nombres` AS `Nombres`, `c`.`Apellidos` AS `Apellidos`, `c`.`Telefono` AS `Telefono`, `c`.`Direccion` AS `Direccion`, `nc`.`Fecha` AS `Fecha`, coalesce(sum(`pc`.`Cantidad` * `pc`.`PrecioVenta`),0) AS `Monto` FROM ((`nota_catalogo` `nc` left join `clientes` `c` on(`nc`.`idClientes` = `c`.`Id`)) left join `producto_catalogo` `pc` on(`nc`.`Id` = `pc`.`IdNota_Catalogo`)) GROUP BY `nc`.`Id`, `c`.`Nombres`, `c`.`Apellidos`, `nc`.`Fecha` ORDER BY `nc`.`Id` ASC ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_productos`
--
DROP TABLE IF EXISTS `view_productos`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_productos`  AS SELECT `p`.`Id` AS `Id`, `p`.`Nombre` AS `Nombre`, coalesce(sum(`l`.`Cantidad`),0) AS `Cantidad`, `p`.`PrecioVenta` AS `PrecioVenta`, `c`.`Nombre` AS `categoria`, `p`.`Status` AS `Status` FROM ((`productos` `p` left join `categoria` `c` on(`p`.`IdCategoria` = `c`.`Id`)) left join `lotes` `l` on(`p`.`Id` = `l`.`IdProductos`)) GROUP BY `p`.`Id`, `p`.`Nombre`, `p`.`PrecioVenta`, `c`.`Nombre`, `p`.`Status` ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_producto_catalogo`
--
DROP TABLE IF EXISTS `view_producto_catalogo`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_producto_catalogo`  AS SELECT `pc`.`IdNota_Catalogo` AS `IdNota_catalogo`, `pc`.`IdProductos` AS `IdProductos`, `p`.`Nombre` AS `Nombre`, `pc`.`Cantidad` AS `Cantidad`, `pc`.`PrecioVenta` AS `PrecioVenta`, `nc`.`Fecha` AS `Fecha` FROM ((`producto_catalogo` `pc` left join `productos` `p` on(`pc`.`IdProductos` = `p`.`Id`)) left join `nota_catalogo` `nc` on(`pc`.`IdNota_Catalogo` = `nc`.`Id`)) ;

-- --------------------------------------------------------

--
-- Estructura para la vista `view_proveedores_productos`
--
DROP TABLE IF EXISTS `view_proveedores_productos`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_proveedores_productos`  AS SELECT `pp`.`IdProveedores` AS `IdProveedores`, `pro`.`Nombre` AS `NombreProveedores`, `prod`.`Nombre` AS `NombreProductos`, `pp`.`IdProductos` AS `IdProductos` FROM ((`proveedores_productos` `pp` left join `proveedores` `pro` on(`pp`.`IdProveedores` = `pro`.`Id`)) left join `productos` `prod` on(`prod`.`Id` = `pp`.`IdProductos`)) ;

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `auditoria`
--
ALTER TABLE `auditoria`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `idUsuarios` (`IdUsuarios`);

--
-- Indices de la tabla `categoria`
--
ALTER TABLE `categoria`
  ADD PRIMARY KEY (`Id`);

--
-- Indices de la tabla `clientes`
--
ALTER TABLE `clientes`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `Usuarios_IdUsuarios_Clientes` (`IdUsuarios`);

--
-- Indices de la tabla `compras`
--
ALTER TABLE `compras`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `Proveedores_IdProveedores_Compras` (`IdProveedores`),
  ADD KEY `Proveedores_IdProveedores_Productos` (`IdProductos`);

--
-- Indices de la tabla `lotes`
--
ALTER TABLE `lotes`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `Productos_IdProductos_Lotes` (`IdProductos`),
  ADD KEY `Compras_IdCompras_Lotes` (`IdCompras`),
  ADD KEY `Usuarios_IdUsuarios_Lotes` (`IdUsuarios`);

--
-- Indices de la tabla `nota_catalogo`
--
ALTER TABLE `nota_catalogo`
  ADD PRIMARY KEY (`Id`) USING BTREE,
  ADD KEY `Clientes_IdClientes_Nota_Catalogo` (`idClientes`),
  ADD KEY `Usuarios_IdUsuarios_Nota_Clientes` (`IdUsuarios`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `Categoria_IdCategoria_Productos` (`IdCategoria`) USING BTREE,
  ADD KEY `Usuarios_IdUsuarios_Productos` (`IdUsuarios`);

--
-- Indices de la tabla `producto_catalogo`
--
ALTER TABLE `producto_catalogo`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `Nota_Catalogo_IdNota_Catalogo_Producto_Catalogo` (`IdNota_Catalogo`),
  ADD KEY `Productos_IdProductos_Producto_Catalogo` (`IdProductos`);

--
-- Indices de la tabla `proveedores`
--
ALTER TABLE `proveedores`
  ADD PRIMARY KEY (`Id`),
  ADD KEY `Usuarios_IdUsuarios_Proveedores` (`IdUsuarios`);

--
-- Indices de la tabla `proveedores_productos`
--
ALTER TABLE `proveedores_productos`
  ADD KEY `Productos_IdProductos_Proveedores_Productos` (`IdProductos`),
  ADD KEY `Usuarios_IdUsuarios_Proveedores_Productos` (`IdUsuarios`),
  ADD KEY `Proveedores_IdProveedores_Proveedores_Productos` (`IdProveedores`);

--
-- Indices de la tabla `trigger_control`
--
ALTER TABLE `trigger_control`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`Id`),
  ADD UNIQUE KEY `Username` (`Username`),
  ADD KEY `fk_usuarios` (`IdUsuarios`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `auditoria`
--
ALTER TABLE `auditoria`
  MODIFY `Id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=258;

--
-- AUTO_INCREMENT de la tabla `categoria`
--
ALTER TABLE `categoria`
  MODIFY `Id` int(2) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `clientes`
--
ALTER TABLE `clientes`
  MODIFY `Id` int(9) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT de la tabla `compras`
--
ALTER TABLE `compras`
  MODIFY `Id` int(8) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `lotes`
--
ALTER TABLE `lotes`
  MODIFY `Id` int(8) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=24;

--
-- AUTO_INCREMENT de la tabla `nota_catalogo`
--
ALTER TABLE `nota_catalogo`
  MODIFY `Id` int(16) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=70;

--
-- AUTO_INCREMENT de la tabla `producto_catalogo`
--
ALTER TABLE `producto_catalogo`
  MODIFY `Id` int(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=54;

--
-- AUTO_INCREMENT de la tabla `proveedores`
--
ALTER TABLE `proveedores`
  MODIFY `Id` int(8) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT de la tabla `trigger_control`
--
ALTER TABLE `trigger_control`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `Id` int(5) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `auditoria`
--
ALTER TABLE `auditoria`
  ADD CONSTRAINT `idUsuarios` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `clientes`
--
ALTER TABLE `clientes`
  ADD CONSTRAINT `Usuarios_IdUsuarios_Clientes` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `compras`
--
ALTER TABLE `compras`
  ADD CONSTRAINT `Proveedores_IdProveedores_Productos` FOREIGN KEY (`IdProductos`) REFERENCES `productos` (`Id`),
  ADD CONSTRAINT `Proveedores_IdProveedores_Proveedores_Compras` FOREIGN KEY (`IdProveedores`) REFERENCES `proveedores` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `lotes`
--
ALTER TABLE `lotes`
  ADD CONSTRAINT `Compras_IdCompras_Lotes` FOREIGN KEY (`IdCompras`) REFERENCES `compras` (`Id`),
  ADD CONSTRAINT `Productos_IdProductos_Lotes` FOREIGN KEY (`IdProductos`) REFERENCES `productos` (`Id`),
  ADD CONSTRAINT `Usuarios_IdUsuarios_Lotes` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `nota_catalogo`
--
ALTER TABLE `nota_catalogo`
  ADD CONSTRAINT `Usuarios_IdUsuarios_Nota_Clientes` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `productos`
--
ALTER TABLE `productos`
  ADD CONSTRAINT `Categoria_IdCategoria_Productos` FOREIGN KEY (`IdCategoria`) REFERENCES `categoria` (`Id`),
  ADD CONSTRAINT `Usuarios_IdUsuarios_Productos` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `producto_catalogo`
--
ALTER TABLE `producto_catalogo`
  ADD CONSTRAINT `Nota_Catalogo_IdNota_Catalogo_Producto_Catalogo` FOREIGN KEY (`IdNota_Catalogo`) REFERENCES `nota_catalogo` (`Id`),
  ADD CONSTRAINT `Productos_IdProductos_Producto_Catalogo` FOREIGN KEY (`IdProductos`) REFERENCES `productos` (`Id`);

--
-- Filtros para la tabla `proveedores`
--
ALTER TABLE `proveedores`
  ADD CONSTRAINT `Usuarios_IdUsuarios_Proveedores` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `proveedores_productos`
--
ALTER TABLE `proveedores_productos`
  ADD CONSTRAINT `Productos_IdProductos_Proveedores_Productos` FOREIGN KEY (`IdProductos`) REFERENCES `productos` (`Id`),
  ADD CONSTRAINT `Proveedores_IdProveedores_Proveedores_Productos` FOREIGN KEY (`IdProveedores`) REFERENCES `proveedores` (`Id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `Usuarios_IdUsuarios_Proveedores_Productos` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

--
-- Filtros para la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD CONSTRAINT `fk_usuarios` FOREIGN KEY (`IdUsuarios`) REFERENCES `usuarios` (`Id`) ON DELETE SET NULL ON UPDATE SET NULL;

DELIMITER $$
--
-- Eventos
--
CREATE DEFINER=`root`@`localhost` EVENT `eliminar_lotes_vencidos` ON SCHEDULE EVERY 1 DAY STARTS '2025-07-02 05:17:37' ON COMPLETION NOT PRESERVE ENABLE DO DELETE FROM lotes
  WHERE FechaExpiracion < CURDATE()$$

DELIMITER ;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
