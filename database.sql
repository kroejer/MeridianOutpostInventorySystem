CREATE DATABASE IF NOT EXISTS meridian_outpost_inventory_db;
USE meridian_outpost_inventory_db;

CREATE TABLE IF NOT EXISTS items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(100) NOT NULL,
    value DEC(10,2) NOT NULL,
    weight DEC(5,2) NOT NULL,
    item_type VARCHAR(50) NOT NULL,
    max_stackable INT NOT NULL DEFAULT 1,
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
    energy_cells_capacity INT,
    CHECK (max_stackable > 0)
    );

CREATE TABLE IF NOT EXISTS inventory (
    inventory_id INT PRIMARY KEY AUTO_INCREMENT,
    current_weight DEC(5,2) NOT NULL DEFAULT 0.00,
    max_weight DEC(5,2) NOT NULL DEFAULT 60.00,
    unlocked_slots INT NOT NULL DEFAULT 40
    );

CREATE TABLE IF NOT EXISTS item_in_inventory (
    id INT PRIMARY KEY AUTO_INCREMENT,
    inventory_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    slot_number INT,
    is_equipped BOOLEAN NOT NULL DEFAULT FALSE,
    CHECK (quantity > 0),
    FOREIGN KEY (inventory_id) REFERENCES inventory(inventory_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE CASCADE
    );

INSERT INTO items (name, description, value, weight, item_type, max_stackable, durability, hand_type, technology_tier)
VALUES
    ('Utility Wrench', 'Standard alloy wrench for basic outpost maintenance.', 25.00, 1.20, 'TOOL', 1, 100, 'MAIN_HAND', 'TIER1'),
    ('Plasma Torch', 'Compact high-heat cutter for hull repairs and salvage.', 140.00, 2.50, 'TOOL', 1, 150, 'MAIN_HAND', 'TIER2'),
    ('Mineral Scanner', 'Handheld scanner that detects subterranean ore veins.', 280.00, 1.40, 'TOOL', 1, 200, 'OFF_HAND', 'TIER3'),
    ('Laser Mining Drill', 'Heavy-duty rotary laser drill for dense asteroid rock.', 520.00, 6.80, 'TOOL', 1, 250, 'TWO_HANDED', 'TIER4'),
    ('Quantum Fabricator', 'Portable molecular assembler for rapid field repairs.', 950.00, 3.60, 'TOOL', 1, 300, 'TWO_HANDED', 'TIER5');

INSERT INTO items (name, description, value, weight, item_type, max_stackable, defense, heat_resistance, cold_resistance, oxygen_tank_capacity, technology_tier)
VALUES
    ('Outpost Work Vest', 'Reinforced utility vest offering light impact protection.', 85.00, 3.50, 'PROTECTIVEEQUIPMENT', 1, 15, 10, 15, 0.00, 'TIER1'),
    ('Thermal Explorer Suit', 'Insulated surface suit built for frozen frontier sectors.', 260.00, 7.20, 'PROTECTIVEEQUIPMENT', 1, 30, 20, 65, 120.00, 'TIER2'),
    ('Volcanic Hazard Rig', 'Heat-shielded armor designed for geothermal mining zones.', 480.00, 9.50, 'PROTECTIVEEQUIPMENT', 1, 45, 80, 25, 180.00, 'TIER3'),
    ('Deep-Space EVA Armor', 'Pressurized composite suit with extended oxygen reserves.', 790.00, 11.40, 'PROTECTIVEEQUIPMENT', 1, 65, 55, 75, 360.00, 'TIER4'),
    ('Aegis Exo-Frame', 'Powered meridian combat suit with adaptive plating.', 1450.00, 14.00, 'PROTECTIVEEQUIPMENT', 1, 95, 85, 85, 500.00, 'TIER5');

INSERT INTO items (name, description, value, weight, item_type, max_stackable, energy_capacity, energy_cell_type)
VALUES
    ('Standard Lithium Cell', 'Reliable low-output battery for tools and lanterns.', 15.00, 0.30, 'ENERGYCELLS', 20, 50.00, 'Lithium'),
    ('High-Capacity Ion Cell', 'Rechargeable power cell suited for scanners and sidearms.', 45.00, 0.45, 'ENERGYCELLS', 15, 120.00, 'Ion'),
    ('Plasma Fuel Cartridge', 'Pressurized plasma container for heavy torches and rifles.', 95.00, 0.80, 'ENERGYCELLS', 10, 250.00, 'Plasma'),
    ('Cryo-Capacitor Core', 'Supercooled energy core delivering stable high voltage.', 210.00, 1.25, 'ENERGYCELLS', 5, 500.00, 'Cryo'),
    ('Zero-Point Microcell', 'Experimental meridian cell with massive energy density.', 490.00, 0.90, 'ENERGYCELLS', 5, 950.00, 'Quantum');

INSERT INTO items (name, description, value, weight, item_type, max_stackable, health_gain, energy_gain, damage_reduction)
VALUES
    ('Field Bandage', 'Sterile adhesive dressing for minor cuts and burns.', 12.00, 0.15, 'MEDICALSUPPLIES', 20, 20, 0, 0.00),
    ('Adrenaline Injector', 'Fast-acting stimulant that restores stamina in combat.', 35.00, 0.20, 'MEDICALSUPPLIES', 10, 10, 45, 5.00),
    ('Trauma Medkit', 'Complete emergency kit for treating severe field wounds.', 80.00, 0.90, 'MEDICALSUPPLIES', 5, 65, 15, 10.00),
    ('Nano-Repair Gel', 'Bio-active gel that rapidly seals tissue and numbs pain.', 165.00, 0.40, 'MEDICALSUPPLIES', 10, 90, 20, 20.00),
    ('Combat Bio-Shield', 'Advanced serum boosting regeneration and pain resistance.', 290.00, 0.35, 'MEDICALSUPPLIES', 5, 50, 40, 35.00);

INSERT INTO items (name, description, value, weight, item_type, max_stackable, technology_tier, research_points_required)
VALUES
    ('Signal Relay Beacon', 'Deployable transponder that extends outpost comms range.', 110.00, 1.80, 'SPECIALTECHITEM', 1, 'TIER1', 50),
    ('Atmospheric Analyzer', 'Sensor module measuring air toxicity and spore density.', 240.00, 1.50, 'SPECIALTECHITEM', 1, 'TIER2', 120),
    ('Holo-Map Projector', 'Compact tactical unit projecting 3D terrain topology.', 430.00, 1.10, 'SPECIALTECHITEM', 1, 'TIER3', 250),
    ('Stealth Cloak Module', 'Light-bending emitter that masks heat and visual profile.', 880.00, 2.20, 'SPECIALTECHITEM', 1, 'TIER4', 500),
    ('Subspace Warp Core', 'Prototype meridian beacon enabling instant supply drops.', 1800.00, 5.40, 'SPECIALTECHITEM', 1, 'TIER5', 1000);

INSERT INTO items (name, description, value, weight, item_type, max_stackable, hand_type, technology_tier, damage, energy_cells_capacity)
VALUES
    ('Stun Baton', 'Non-lethal shock baton for close-quarters outpost defense.', 60.00, 1.10, 'WEAPON', 1, 'MAIN_HAND', 'TIER1', 18, 2),
    ('Pulse Pistol', 'Lightweight energy sidearm with accurate short-range fire.', 175.00, 1.35, 'WEAPON', 1, 'MAIN_HAND', 'TIER2', 32, 6),
    ('Arc Shield Emitter', 'Off-hand kinetic barrier projector with shock discharge.', 260.00, 2.40, 'WEAPON', 1, 'OFF_HAND', 'TIER3', 24, 4),
    ('Plasma Carbine', 'Versatile automatic rifle firing superheated plasma bolts.', 490.00, 4.20, 'WEAPON', 1, 'TWO_HANDED', 'TIER4', 58, 12),
    ('Railgun Mark IV', 'High-velocity electromagnetic rifle for armored targets.', 1120.00, 7.60, 'WEAPON', 1, 'TWO_HANDED', 'TIER5', 115, 8);

INSERT INTO inventory (current_weight, max_weight, unlocked_slots)
VALUES ( 0.00, 60.00, 40);

INSERT INTO item_in_inventory (inventory_id, item_id, quantity, slot_number, is_equipped)
VALUES
    (1, 1, 1, 1, true),
    (1, 16, 20, 2, false),
    (1, 11, 20, 3, false),
    (1, 7, 1, 4, true),
    (1, 3, 1, 5, true),
    (1, 30, 1, 6, false);