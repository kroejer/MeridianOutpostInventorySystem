CREATE DATABASE IF NOT EXISTS meridian_outpost_inventory_db;
USE meridian_outpost_inventory_db;

CREATE TABLE IF NOT EXISTS items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(100) NOT NULL,
    value INT NOT NULL,
    weight DEC(5,2) NOT NULL,
    item_type VARCHAR(50) NOT NULL,
    durability INT,
    hand_type VARCHAR(50),
    technology_tier VARCHAR(50),
    defense INT,
    heat_resistance INT,
    cold_resistance INT,
    oxygen_tank_capacity DEC(5,2),
    energy_capacity DEC(5,2),
    energy_cell_type VARCHAR(50),
    health_gain INT,
    energy_gain INT,
    damage_reduction DEC(5,2),
    research_points_required INT,
    damage INT,
    energy_cells_capacity INT
    );

INSERT INTO items (name, description, value, weight, item_type, durability, hand_type, technology_tier, defense, heat_resistance, cold_resistance,
                   oxygen_tank_capacity, energy_capacity, energy_cell_type, health_gain, energy_gain, damage_reduction, research_points_required,
                   damage, energy_cells_capacity) VALUES
    ('Flashlight', 'Bright hand-held light for dark passages.', 120, 0.80, 'TOOL', 100, 'MAIN_HAND', 'TIER1', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Glowstick', 'Single-use chemical light stick.', 25, 0.20, 'TOOL', 20, 'MAIN_HAND', 'TIER1', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Flare', 'High-visibility emergency signal with heat output.', 75, 0.50, 'TOOL', 30, 'OFF_HAND', 'TIER1', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Plasma cutter', 'Precision cutting tool for metal and alloys.', 950, 3.20, 'TOOL', 180, 'TWO_HANDED', 'TIER3', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Repair tool', 'Portable kit for field repairs and maintenance.', 450, 2.10, 'TOOL', 150, 'MAIN_HAND', 'TIER2', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Jetpack', 'Compact thruster pack for short flight bursts.', 2200, 12.50, 'TOOL', 240, 'OFF_HAND', 'TIER4', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),

    ('Exosuit', 'Reinforced full-body suit for hazardous operations.', 3200, 18.00, 'PROTECTIVEEQUIPMENT', NULL, NULL, 'TIER4', 80, 65, 65, 45.00, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Boots', 'Armored boots with magnetic soles.', 650, 2.40, 'PROTECTIVEEQUIPMENT', NULL, NULL, 'TIER2', 30, 25, 25, 0.00, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Helmet', 'Sealed helmet with visor and communication support.', 900, 1.80, 'PROTECTIVEEQUIPMENT', NULL, NULL, 'TIER3', 45, 40, 40, 8.00, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
    ('Gloves', 'Insulated gloves for heat and impact protection.', 380, 0.60, 'PROTECTIVEEQUIPMENT', NULL, NULL, 'TIER2', 20, 35, 35, 0.00, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),

    ('Bandages', 'Sterile bandages for closing minor wounds.', 40, 0.15, 'MEDICALSUPPLIES', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 25, 0, 0.05, NULL, NULL, NULL),
    ('Healing gel', 'Regenerative gel for rapid tissue recovery.', 180, 0.30, 'MEDICALSUPPLIES', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 50, 5, 0.10, NULL, NULL, NULL),
    ('Energy pills', 'Stimulant pills that restore stamina and energy.', 150, 0.10, 'MEDICALSUPPLIES', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, 40, 0.00, NULL, NULL, NULL),
    ('Slurp juice', 'Restorative drink that improves health and vitality.', 220, 0.50, 'MEDICALSUPPLIES', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 40, 25, 0.15, NULL, NULL, NULL),

    ('Weapon power cells', 'High-output cells for weapons and drones.', 320, 0.60, 'ENERGYCELLS', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 120.00, 'WEAPON', NULL, NULL, NULL, NULL, NULL, NULL),
    ('Spaceship fuel cells', 'Heavy fuel cells for spacecraft propulsion.', 1800, 8.50, 'ENERGYCELLS', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 500.00, 'SPACESHIP', NULL, NULL, NULL, NULL, NULL, NULL),
    ('Tool energy cells', 'Rechargeable cells for portable tools.', 180, 0.40, 'ENERGYCELLS', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 80.00, 'TOOL', NULL, NULL, NULL, NULL, NULL, NULL),
    ('Suit energy cells', 'Compact cells for powered protective suits.', 480, 1.20, 'ENERGYCELLS', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 160.00, 'SUIT', NULL, NULL, NULL, NULL, NULL, NULL),

    ('Planet scanner', 'Maps resources and atmospheric hazards on nearby planets.', 2600, 4.50, 'SPECIALTECHNOLOGY', NULL, NULL, 'TIER4', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 500, NULL, NULL),
    ('Portable Fusion reactor', 'Compact fusion reactor for off-grid power generation.', 8500, 25.00, 'SPECIALTECHNOLOGY', NULL, NULL, 'TIER5', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1200, NULL, NULL),
    ('Drone', 'Remote reconnaissance drone with basic autonomous routing.', 1900, 2.20, 'SPECIALTECHNOLOGY', NULL, NULL, 'TIER3', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 350, NULL, NULL),

    ('Pistol', 'Compact sidearm for close-range defense.', 600, 1.10, 'WEAPON', NULL, 'MAIN_HAND', 'TIER2', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 25, 12),
    ('Assault Rifle', 'Automatic rifle for sustained combat engagements.', 1600, 4.20, 'WEAPON', NULL, 'TWO_HANDED', 'TIER3', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 42, 30),
    ('Shotgun', 'Wide-spread weapon effective at short range.', 1250, 3.80, 'WEAPON', NULL, 'TWO_HANDED', 'TIER3', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 55, 8);


CREATE TABLE IF NOT EXISTS inventory (
    id INT PRIMARY KEY AUTO_INCREMENT

);

CREATE TABLE IF NOT EXISTS item_in_inventory (
    id INT PRIMARY KEY AUTO_INCREMENT,
    FK,
    FK
);