INSERT INTO users (name, email, phone, role) VALUES
('Alice Admin', 'alice.admin@example.com', '555-1001', 'ADMIN'),
('Victor Volunteer', 'victor.vol@example.com', '555-2001', 'VOLUNTEER'),
('Betty Beneficiary', 'betty.beneficiary@example.com', '555-3001', 'BENEFICIARY');

INSERT INTO resources (name, category, description, quantity_available, unit, location) VALUES
('Rice Bags', 'Food', '50kg rice bags', 200, 'bag', 'Warehouse A'),
('Water Bottles', 'Water', '1L bottled water', 500, 'bottle', 'Warehouse B'),
('Medical Kits', 'Health', 'Basic medical supplies', 120, 'kit', 'Clinic Store');

INSERT INTO resource_requests (resource_id, requester_id, quantity_requested, status, approved_by, notes) VALUES
(1, 3, 5, 'PENDING', NULL, 'Initial request'),
(2, 2, 20, 'APPROVED', 1, 'Urgent distribution');
