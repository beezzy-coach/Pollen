-- Communes de démonstration (code INSEE, nom, code postal, coordonnées de la mairie).
-- L'import complet des ~35 000 communes depuis l'API Géo est le ticket POL-014.
INSERT INTO commune (insee_code, name, postal_code, latitude, longitude) VALUES
    ('69123', 'Lyon',        '69001', 45.7640, 4.8357),
    ('38185', 'Grenoble',    '38000', 45.1885, 5.7245),
    ('34172', 'Montpellier', '34000', 43.6108, 3.8767),
    ('13055', 'Marseille',   '13001', 43.2965, 5.3698),
    ('31555', 'Toulouse',    '31000', 43.6047, 1.4442),
    ('33063', 'Bordeaux',    '33000', 44.8378, -0.5792),
    ('44109', 'Nantes',      '44000', 47.2184, -1.5536),
    ('75056', 'Paris',       '75001', 48.8566, 2.3522),
    ('59350', 'Lille',       '59000', 50.6292, 3.0573),
    ('67482', 'Strasbourg',  '67000', 48.5734, 7.7521),
    ('26362', 'Valence',     '26000', 44.9334, 4.8924),
    ('42218', 'Saint-Étienne', '42000', 45.4397, 4.3872);
