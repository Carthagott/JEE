-- Donnees initiales des ecrans chambres / salles.
-- Les champs propres au front sont encodes dans 'description' :
--   chambre : type=<type>|prix=<prix>|statut=<statut>
--   salle   : equipements=<equipements>|prix=<prix>|statut=<statut>
-- Insertion idempotente : les lignes deja presentes ne sont pas ecrasees.

-- Chambres
INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'CHAMBRE', 1, 1, 'type=Simple|prix=75.0|statut=Disponible', NULL, '101'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'CHAMBRE' AND r.numero = '101');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'CHAMBRE', 1, 2, 'type=Double|prix=95.0|statut=Occupée', NULL, '102'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'CHAMBRE' AND r.numero = '102');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'CHAMBRE', 1, 2, 'type=Double|prix=105.0|statut=Disponible', NULL, '103'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'CHAMBRE' AND r.numero = '103');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'CHAMBRE', 2, 4, 'type=Suite|prix=180.0|statut=En maintenance', NULL, '201'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'CHAMBRE' AND r.numero = '201');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'CHAMBRE', 2, 4, 'type=Familiale|prix=150.0|statut=Disponible', NULL, '202'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'CHAMBRE' AND r.numero = '202');

-- Salles
INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'SALLE', 0, 20, 'equipements=Vidéoprojecteur, Wi-Fi|prix=120.0|statut=Disponible', 'Salle Horizon', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'SALLE' AND r.nom = 'Salle Horizon');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'SALLE', 0, 50, 'equipements=Écran, Sonorisation, Wi-Fi|prix=250.0|statut=Réservée', 'Salle Atlantique', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'SALLE' AND r.nom = 'Salle Atlantique');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'SALLE', 0, 12, 'equipements=Écran, Wi-Fi|prix=90.0|statut=Disponible', 'Salle Dune', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'SALLE' AND r.nom = 'Salle Dune');

INSERT INTO ressource (type_ressource, etage, capacite, description, nom, numero)
SELECT 'SALLE', 0, 100, 'equipements=Vidéoprojecteur, Sonorisation, Wi-Fi|prix=450.0|statut=En maintenance', 'Salle Opale', NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ressource r WHERE r.type_ressource = 'SALLE' AND r.nom = 'Salle Opale');
