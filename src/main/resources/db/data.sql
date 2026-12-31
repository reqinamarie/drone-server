-- ==========================================
-- DRONE MODEL REFERENCE DATA
-- ==========================================

INSERT INTO drone_model (model, weight_limit)
VALUES
    ('LIGHTWEIGHT', 200),
    ('MIDDLEWEIGHT', 400),
    ('CRUISERWEIGHT', 600),
    ('HEAVYWEIGHT', 1000);


-- ==========================================
-- DRONE INITIAL DATA
-- ==========================================

INSERT INTO drone
    (id, serial_number, model, battery_capacity, state)
VALUES
    (1, 'DRONE001', 'LIGHTWEIGHT', 100, 'IDLE'),
    (2, 'DRONE002', 'LIGHTWEIGHT', 85, 'IDLE'),
    (3, 'DRONE003', 'MIDDLEWEIGHT', 75, 'IDLE'),
    (4, 'DRONE004', 'MIDDLEWEIGHT', 20, 'IDLE'),
    (5, 'DRONE005', 'CRUISERWEIGHT', 90, 'IDLE'),
    (6, 'DRONE006', 'CRUISERWEIGHT', 60, 'IDLE'),
    (7, 'DRONE007', 'HEAVYWEIGHT', 100, 'IDLE'),
    (8, 'DRONE008', 'HEAVYWEIGHT', 45, 'IDLE'),
    (9, 'DRONE009', 'MIDDLEWEIGHT', 80, 'LOADED'),
    (10, 'DRONE010', 'HEAVYWEIGHT', 55, 'DELIVERING');


-- ==========================================
-- MEDICATION INITIAL DATA
-- ==========================================

INSERT INTO medication
    (id, name, weight, code, image, drone_id)
VALUES
    (1, 'Paracetamol_500mg', 50, 'MED001',
     'https://example.com/images/paracetamol.png', 9),

    (2, 'Amoxicillin_250mg', 100, 'MED002',
     'https://example.com/images/amoxicillin.png', 9),

    (3, 'Insulin_10ml', 150, 'MED003',
     'https://example.com/images/insulin.png', 10),

    (4, 'Epinephrine_1mg', 100, 'MED004',
     'https://example.com/images/epinephrine.png', 10),

    (5, 'Ibuprofen_200mg', 50, 'MED005',
     'https://example.com/images/ibuprofen.png', NULL);