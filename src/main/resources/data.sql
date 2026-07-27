-- Données de test pour la démonstration
INSERT INTO customer (first_name, last_name, email, phone, password_hash, created_at) VALUES
('Jean', 'Dupont', 'jean.dupont@email.fr', '0612345678', 'hash123', CURRENT_TIMESTAMP),
('Marie', 'Martin', 'marie.martin@email.fr', '0698765432', 'hash456', CURRENT_TIMESTAMP),
('Pierre', 'Bernard', 'pierre.bernard@email.fr', '0655555555', 'hash789', CURRENT_TIMESTAMP);

INSERT INTO product (name, description, price, stock_quantity, category, sku, created_at) VALUES
('Ordinateur Portable', 'PC portable 15 pouces 16Go RAM', 899.99, 25, 'Informatique', 'PC-001', CURRENT_TIMESTAMP),
('Souris Sans Fil', 'Souris ergonomique Bluetooth', 29.99, 150, 'Accessoires', 'ACC-001', CURRENT_TIMESTAMP),
('Clavier Mécanique', 'Clavier RGB switch Cherry MX', 79.99, 80, 'Accessoires', 'ACC-002', CURRENT_TIMESTAMP),
('Écran 27"', 'Moniteur 4K IPS 27 pouces', 349.99, 15, 'Informatique', 'MON-001', CURRENT_TIMESTAMP),
('Casque Audio', 'Casque sans fil réduction bruit', 199.99, 45, 'Audio', 'AUD-001', CURRENT_TIMESTAMP),
('Webcam HD', 'Caméra 1080p avec microphone', 59.99, 60, 'Accessoires', 'ACC-003', CURRENT_TIMESTAMP),
('Disque SSD 1To', 'SSD NVMe 3500 Mo/s', 89.99, 100, 'Stockage', 'STO-001', CURRENT_TIMESTAMP),
('Hub USB-C', 'Hub 7-en-1 USB-C', 39.99, 70, 'Accessoires', 'ACC-004', CURRENT_TIMESTAMP);
