-- Fog Carport: test data
-- Run after schema_postgres.sql
-- Item numbers and prices are our own (we don't have Fog's real numbers)

SET search_path TO public;

-- Materials used by the calculator. Wood: price per meter
INSERT INTO material (item_number, name, unit, price) VALUES
                                                          ('1001', '97x97 mm trykimp. stolpe', 'm', 45.00),
                                                          ('1002', '45x195 mm spærtræ ubh.',   'm', 40.00),
                                                          ('1003', '25x200 mm trykimp. brædt', 'm', 35.00),
                                                          ('1004', '25x125 mm trykimp. brædt', 'm', 25.00),
                                                          ('1005', '19x100 mm trykimp. brædt', 'm', 15.00),
                                                          ('1006', 'Plastmo Ecolite blåtonet 600 cm', 'stk', 350.00),
                                                          ('1007', 'Plastmo Ecolite blåtonet 360 cm', 'stk', 210.00);

-- admin@fog.dk / test1234
INSERT INTO users (name, email, phone_number, address, password_hash, is_admin) VALUES
    ('Fog Admin', 'admin@fog.dk', '47179944', 'Lyshøjvej 14, 3650 Ølstykke',
     '$2a$10$39ruK5CW6Z.F.6tokjNCsuv1SfRNZLu4Cjqiw368c9oGE0Gfa3D6a', true);
