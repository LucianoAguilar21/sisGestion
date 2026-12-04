
USE sisgestion;

-- ROLES
INSERT INTO roles (name, description)
VALUES
('ADMIN', 'Administrador del sistema'),
('USER', 'Usuario operativo');

-- ALICUOTAS DE IVA
-- Son valores iniciales configurables.
INSERT INTO tax_rates (code, name, rate)
VALUES
('EXEMPT', 'Exento', 0.00),
('IVA_10_5', 'IVA 10.5%', 10.50),
('IVA_21', 'IVA 21%', 21.00),
('IVA_27', 'IVA 27%', 27.00);

-- MEDIOS DE PAGO
INSERT INTO payment_methods (code, name)
VALUES
('CASH', 'Efectivo'),
('TRANSFER', 'Transferencia bancaria'),
('DEBIT_CARD', 'Tarjeta de débito'),
('CREDIT_CARD', 'Tarjeta de crédito'),
('OTHER', 'Otro');

-- CATEGORIA INICIAL PARA PODER REGISTRAR PRODUCTOS
INSERT INTO categories (name, description)
VALUES ('General', 'Categoria inicial de productos');