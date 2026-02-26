INSERT INTO batch (batch_name, description) VALUES
('A', 'Monday, Wednesday, Friday'),
('B', 'Tuesday, Thursday');

INSERT INTO seat (seat_number, floor, zone, is_active) VALUES
('S01', '1', 'Z1', TRUE), ('S02', '1', 'Z1', TRUE), ('S03', '1', 'Z1', TRUE), ('S04', '1', 'Z1', TRUE), ('S05', '1', 'Z1', TRUE),
('S06', '1', 'Z1', TRUE), ('S07', '1', 'Z1', TRUE), ('S08', '1', 'Z1', TRUE), ('S09', '1', 'Z1', TRUE), ('S10', '1', 'Z1', TRUE),
('S11', '1', 'Z2', TRUE), ('S12', '1', 'Z2', TRUE), ('S13', '1', 'Z2', TRUE), ('S14', '1', 'Z2', TRUE), ('S15', '1', 'Z2', TRUE),
('S16', '1', 'Z2', TRUE), ('S17', '1', 'Z2', TRUE), ('S18', '1', 'Z2', TRUE), ('S19', '1', 'Z2', TRUE), ('S20', '1', 'Z2', TRUE),
('S21', '2', 'Z1', TRUE), ('S22', '2', 'Z1', TRUE), ('S23', '2', 'Z1', TRUE), ('S24', '2', 'Z1', TRUE), ('S25', '2', 'Z1', TRUE),
('S26', '2', 'Z1', TRUE), ('S27', '2', 'Z1', TRUE), ('S28', '2', 'Z1', TRUE), ('S29', '2', 'Z1', TRUE), ('S30', '2', 'Z1', TRUE),
('S31', '2', 'Z2', TRUE), ('S32', '2', 'Z2', TRUE), ('S33', '2', 'Z2', TRUE), ('S34', '2', 'Z2', TRUE), ('S35', '2', 'Z2', TRUE),
('S36', '2', 'Z2', TRUE), ('S37', '2', 'Z2', TRUE), ('S38', '2', 'Z2', TRUE), ('S39', '2', 'Z2', TRUE), ('S40', '2', 'Z2', TRUE),
('S41', '1', 'Z3', TRUE), ('S42', '1', 'Z3', TRUE), ('S43', '1', 'Z3', TRUE), ('S44', '1', 'Z3', TRUE), ('S45', '1', 'Z3', TRUE),
('S46', '1', 'Z3', TRUE), ('S47', '1', 'Z3', TRUE), ('S48', '1', 'Z3', TRUE), ('S49', '1', 'Z3', TRUE), ('S50', '1', 'Z3', TRUE);

INSERT INTO system_config (config_key, config_value, description) VALUES
('MAX_DAYS_IN_ADVANCE', '14', 'Maximum days in advance for booking'),
('TOTAL_SEATS', '50', 'Total number of seats'),
('FLOATER_CUTOFF_HOUR', '15', 'Hour (24h) after which unbooked seats become floaters');
