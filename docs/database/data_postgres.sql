-- Fog Carport: test data
-- Run after schema_postgres.sql
-- Item numbers and prices are our own (we don't have Fog's real numbers)

SET search_path TO public;

-- Materials used by the calculator. Wood: price per meter
INSERT INTO material (item_number, name, unit, price) VALUES
                                                          ('1001', '97x97 mm trykimp. stolpe', 'm', 45.00),
                                                          ('1002', '45x195 mm spærtræ ubh.',   'm', 40.00);