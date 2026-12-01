-- V2__seed_data.sql
-- Requires V1__create_schema.sql. Runs once under Flyway, inside its transaction.

-- 1. VAT rates (Spain: general 21%, reduced 10%, super-reduced 4%)
INSERT INTO vat_rates (id, code, rate_percent, description) VALUES
    (1, 'GENERAL',        21.00, 'Tipus general'),
    (2, 'REDUCED',        10.00, 'Tipus reduït'),
    (3, 'SUPER_REDUCED',   4.00, 'Tipus superreduït');

-- 2. Parent products: 10 courses (1-10), 15 books (11-25),
--    10 manufactured (26-35), 15 materials (36-50)
INSERT INTO products (id, name, description, price, image_url, type, vat_rate_id) VALUES
    -- Courses
    (1,  'Iniciació al torn de ceramista',
         'Curs pràctic de quatre sessions per aprendre a centrar i modelar el fang al torn.',
         120.00, 'https://example.com/images/curs-torn.png', 'course', 1),
    (2,  'Esmaltat i cocció de ceràmica',
         'Curs sobre preparació d''esmalts i control de la cocció al forn.',
         95.00, 'https://example.com/images/curs-esmaltat.png', 'course', 1),
    (3,  'Modelatge a mà: tècniques bàsiques',
         'Taller per treballar el fang amb les mans: pinç, plaques i urdit.',
         75.00, 'https://example.com/images/curs-modelatge.png', 'course', 1),
    (4,  'Introducció a la ceràmica de gres',
         'Curs sobre les propietats del gres i la seva elaboració en taller.',
         110.00, 'https://example.com/images/curs-gres.png', 'course', 1),
    (5,  'Decoració amb engobs',
         'Aprendre a aplicar engobs i sgrafiats sobre peces de terrissa.',
         65.00, 'https://example.com/images/curs-engobs.png', 'course', 1),
    (6,  'Seguretat i manteniment del forn',
         'Normes de seguretat, ventilació i manteniment bàsic del forn de ceràmica.',
         45.00, 'https://example.com/images/curs-forn.png', 'course', 1),
    (7,  'Dibuix tècnic per a ceramistes',
         'Lectura de plànols i dibuix de perfils per a la creació de peces tornejades.',
         80.00, 'https://example.com/images/curs-dibuix.png', 'course', 1),
    (8,  'Torn avançat: peces de gran format',
         'Curs intensiu per centrar i aixecar peces de gran volum al torn.',
         260.00, 'https://example.com/images/curs-gran-format.png', 'course', 1),
    (9,  'Restauració de ceràmica tradicional',
         'Tècniques per reparar i restaurar peces de terrissa antiga.',
         175.00, 'https://example.com/images/curs-restauracio.png', 'course', 1),
    (10, 'Taller de ceràmica per a infants',
         'Sessió lúdica d''iniciació al modelatge per a nens i nenes de 6 a 12 anys.',
         40.00, 'https://example.com/images/curs-infants.png', 'course', 1),

    -- Books (superreduced VAT)
    (11, 'El fang i el foc',
         'Introducció als processos tradicionals de la ceràmica artesana.',
         28.50, 'https://example.com/images/llibre-fang.png', 'book', 3),
    (12, 'Història de la terrissa catalana',
         'Recorregut per la terrissa catalana des de l''edat mitjana fins avui.',
         32.00, 'https://example.com/images/llibre-historia.png', 'book', 3),
    (13, 'Esmalts ceràmics: guia pràctica',
         'Receptes i proves per elaborar esmalts a l''abast de l''artesà.',
         24.90, 'https://example.com/images/llibre-esmalts.png', 'book', 3),
    (14, 'Tradició i ofici a la Catalunya interior',
         'Estudi sobre els oficis artesans vinculats al territori.',
         21.00, 'https://example.com/images/llibre-interior.png', 'book', 3),
    (15, 'El torn: manual de l''aprenent',
         'Guia pas a pas per dominar el torn des de les primeres sessions.',
         18.75, 'https://example.com/images/llibre-torn.png', 'book', 3),
    (16, 'Ceràmica popular de Catalunya',
         'Catàleg il·lustrat de les formes i usos de la ceràmica popular.',
         35.00, 'https://example.com/images/llibre-popular.png', 'book', 3),
    (17, 'Colors de la terra',
         'Guia sobre pigments naturals i la seva aplicació en ceràmica.',
         22.40, 'https://example.com/images/llibre-colors.png', 'book', 3),
    (18, 'Forns de llenya: història i pràctica',
         'Funcionament, construcció i cocció dels forns de llenya tradicionals.',
         29.90, 'https://example.com/images/llibre-forns.png', 'book', 3),
    (19, 'Petites peces, grans idees',
         'Projectes de ceràmica de petit format per a principiants.',
         16.50, 'https://example.com/images/llibre-petites.png', 'book', 3),
    (20, 'Argila i memòria',
         'Entrevistes a ceramistes sobre el seu ofici i el seu entorn.',
         27.00, 'https://example.com/images/llibre-memoria.png', 'book', 3),
    (21, 'Eines de l''artesà ceramista',
         'Descripció de les eines bàsiques i el seu ús en el taller.',
         19.95, 'https://example.com/images/llibre-eines.png', 'book', 3),
    (22, 'Del camp al taller',
         'Com es trobava, preparava i transportava l''argila en els tallers tradicionals.',
         23.00, 'https://example.com/images/llibre-camp.png', 'book', 3),
    (23, 'Vidriats tradicionals',
         'Tècniques de vidriat tradicional amb plom i sense plom.',
         26.50, 'https://example.com/images/llibre-vidriats.png', 'book', 3),
    (24, 'Quaderns de dibuix per a ceramistes',
         'Quaderns d''exercicis per practicar formes i proporcions.',
         14.90, 'https://example.com/images/llibre-quaderns.png', 'book', 3),
    (25, 'Mestres i aprenents',
         'Relats sobre la transmissió de l''ofici entre generacions.',
         31.00, 'https://example.com/images/llibre-mestres.png', 'book', 3),

    -- Manufactured products (general VAT)
    (26, 'Gerra de terrissa vidrada',
         'Gerra d''argila torneada i vidrada a mà, apta per a ús alimentari.',
         35.00, 'https://example.com/images/gerra.png', 'manufactured', 1),
    (27, 'Plat de fruita de gres',
         'Plat de gres amb esmalt mat, pensat per presentar fruita.',
         42.00, 'https://example.com/images/plat-fruita.png', 'manufactured', 1),
    (28, 'Vas de flors blau cobalt',
         'Vas de ceràmica amb decoració blau cobalt pintada a mà.',
         28.00, 'https://example.com/images/vas-cobalt.png', 'manufactured', 1),
    (29, 'Tassa de cafè artesana',
         'Tassa de ceràmica feta a mà, amb vidriat interior i exterior.',
         14.50, 'https://example.com/images/tassa.png', 'manufactured', 1),
    (30, 'Bol de ceràmica blanca',
         'Bol de porcelana blanca, de paret fina i acabat brillant.',
         22.00, 'https://example.com/images/bol.png', 'manufactured', 1),
    (31, 'Gerra alta de terrissa',
         'Gerra alta de terrissa sense vidrar, ideal per a flors seques.',
         58.00, 'https://example.com/images/gerra-alta.png', 'manufactured', 1),
    (32, 'Set de tasses i plats',
         'Joc de sis tasses i sis plats de ceràmica esmaltada.',
         65.00, 'https://example.com/images/set-tasses.png', 'manufactured', 1),
    (33, 'Llum de sobretaula de ceràmica',
         'Pantalla de llum de ceràmica amb base torneada.',
         48.00, 'https://example.com/images/llum.png', 'manufactured', 1),
    (34, 'Plat decoratiu amb relleu',
         'Plat decoratiu amb motius en relleu, pensat per penjar a la paret.',
         39.00, 'https://example.com/images/plat-relleu.png', 'manufactured', 1),
    (35, 'Caixa petita de ceràmica',
         'Caixa petita de terrissa amb tapa, ideal per guardar objectes.',
         19.00, 'https://example.com/images/caixa.png', 'manufactured', 1),

    -- Materials (reduced VAT)
    (36, 'Argila vermella 5 kg',
         'Argila vermella per torn, bossa de 5 kg.',
         12.00, 'https://example.com/images/argila-vermella.png', 'material', 2),
    (37, 'Argila blanca 5 kg',
         'Argila blanca de cocció mitjana, bossa de 5 kg.',
         12.50, 'https://example.com/images/argila-blanca.png', 'material', 2),
    (38, 'Argila de gres 10 kg',
         'Argila de gres per a cocció d''alta temperatura, bloc de 10 kg.',
         19.00, 'https://example.com/images/argila-gres.png', 'material', 2),
    (39, 'Esmalt transparent 1 kg',
         'Esmalt transparent brillant per a peces de gres i terrissa.',
         14.00, 'https://example.com/images/esmalt-transparent.png', 'material', 2),
    (40, 'Esmalt blau cobalt 500 g',
         'Esmalt de color blau cobalt, pot de 500 g.',
         9.50, 'https://example.com/images/esmalt-cobalt.png', 'material', 2),
    (41, 'Engobe negre 1 kg',
         'Engobe negre per decorar peces abans de l''esmaltat.',
         11.00, 'https://example.com/images/engobe-negre.png', 'material', 2),
    (42, 'Òxid de ferro 250 g',
         'Òxid de ferro per obtenir tons marrons i vermellosos.',
         6.80, 'https://example.com/images/oxid-ferro.png', 'material', 2),
    (43, 'Pinzell de pèl de marta',
         'Pinzell fi per aplicar esmalts i detalls decoratius.',
         8.90, 'https://example.com/images/pinzell.png', 'material', 2),
    (44, 'Esponja de cel·lulosa',
         'Esponja natural per allisar i netejar peces de fang.',
         2.50, 'https://example.com/images/esponja.png', 'material', 2),
    (45, 'Ganivet de modelar de fusta',
         'Ganivet de fusta per tallar i definir detalls en argila humida.',
         5.40, 'https://example.com/images/ganivet.png', 'material', 2),
    (46, 'Fil de tall d''acer',
         'Fil d''acer per separar peces de l''envà del torn.',
         4.20, 'https://example.com/images/fil-tall.png', 'material', 2),
    (47, 'Paper de vidre fi per a ceràmica',
         'Paper de vidre de gra fi per polir peces seques.',
         3.60, 'https://example.com/images/paper-vidre.png', 'material', 2),
    (48, 'Pastilles de suport per a forn 1 kg',
         'Pastilles refractàries per separar peces durant la cocció.',
         9.00, 'https://example.com/images/pastilles.png', 'material', 2),
    (49, 'Cola per a ceràmica en pols 250 g',
         'Cola en pols per unir fragments de terrissa abans de la cocció.',
         5.90, 'https://example.com/images/cola.png', 'material', 2),
    (50, 'Arena de sílice 5 kg',
         'Arena de sílice per ajustar la textura de la pasta de ceràmica.',
         7.50, 'https://example.com/images/arena.png', 'material', 2);

-- 3. Child rows for each product type
INSERT INTO courses (product_id, duration_minutes) VALUES
    (1, 480), (2, 360), (3, 300), (4, 420), (5, 240),
    (6, 180), (7, 300), (8, 960), (9, 600), (10, 180);

INSERT INTO books (product_id, editorial, isbn) VALUES
    (11, 'Edicions del Taller', '978-84-000-0001-1'),
    (12, 'Editorial Argila',    '978-84-000-0002-8'),
    (13, 'Edicions del Taller', '978-84-000-0003-5'),
    (14, 'Editorial Argila',    '978-84-000-0004-2'),
    (15, 'Edicions del Taller', '978-84-000-0005-9'),
    (16, 'Editorial Argila',    '978-84-000-0006-6'),
    (17, 'Edicions Mediterrània', '978-84-000-0007-3'),
    (18, 'Edicions del Taller', '978-84-000-0008-0'),
    (19, 'Edicions Mediterrània', '978-84-000-0009-7'),
    (20, 'Editorial Argila',    '978-84-000-0010-3'),
    (21, 'Edicions Mediterrània', '978-84-000-0011-0'),
    (22, 'Edicions del Taller', '978-84-000-0012-7'),
    (23, 'Editorial Argila',    '978-84-000-0013-4'),
    (24, 'Edicions Mediterrània', '978-84-000-0014-1'),
    (25, 'Edicions del Taller', '978-84-000-0015-8');

INSERT INTO manufactured_products (product_id, weight_grams, length_cm, width_cm, height_cm) VALUES
    (26, 620.00,  14.00, 14.00, 20.00),
    (27, 480.00,  26.00, 26.00,  5.00),
    (28, 350.00,  12.00, 12.00, 16.00),
    (29, 210.00,   9.00,  9.00,  8.00),
    (30, 390.00,  15.00, 15.00,  7.00),
    (31, 1400.00, 18.00, 18.00, 32.00),
    (32, 1800.00, 30.00, 20.00, 12.00),
    (33, 1100.00, 22.00, 22.00, 28.00),
    (34, 720.00,  30.00, 30.00,  3.00),
    (35, 260.00,  10.00, 10.00,  6.00);

INSERT INTO materials (product_id, weight_grams) VALUES
    (36, 5000.00), (37, 5000.00), (38, 10000.00), (39, 1000.00), (40, 500.00),
    (41, 1000.00), (42, 250.00),  (43, 40.00),    (44, 30.00),    (45, 60.00),
    (46, 20.00),   (47, 50.00),   (48, 1000.00),  (49, 250.00),   (50, 5000.00);

-- 4. Sample orders with snapshot prices and VAT
-- Order 1: 2 x Gerra de terrissa vidrada (21%) + 1 x El fang i el foc (4%)
INSERT INTO orders (id, created_at, subtotal, vat_total, total) VALUES
    (1, now(), 98.50, 15.84, 114.34);

INSERT INTO order_lines (order_id, product_id, quantity, unit_price, vat_rate_percent,
                        line_subtotal, line_vat) VALUES
    (1, 26, 2, 35.00, 21.00, 70.00, 14.70),
    (1, 11, 1, 28.50,  4.00, 28.50,  1.14);

-- Order 2: 1 x Iniciació al torn de ceramista (21%) + 2 x Argila vermella 5 kg (10%)
INSERT INTO orders (id, created_at, subtotal, vat_total, total) VALUES
    (2, now(), 144.00, 27.60, 171.60);

INSERT INTO order_lines (order_id, product_id, quantity, unit_price, vat_rate_percent,
                        line_subtotal, line_vat) VALUES
    (2, 1,  1, 120.00, 21.00, 120.00, 25.20),
    (2, 36, 2,  12.00, 10.00,  24.00,  2.40);

-- 5. Align sequences with the explicit IDs above
SELECT setval(pg_get_serial_sequence('vat_rates', 'id'),   (SELECT MAX(id) FROM vat_rates));
SELECT setval(pg_get_serial_sequence('products', 'id'),    (SELECT MAX(id) FROM products));
SELECT setval(pg_get_serial_sequence('orders', 'id'),     (SELECT MAX(id) FROM orders));
SELECT setval(pg_get_serial_sequence('order_lines', 'id'), (SELECT MAX(id) FROM order_lines));