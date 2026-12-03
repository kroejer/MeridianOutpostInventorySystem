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
CREATE TABLE IF NOT EXISTS inventory (
    id INT PRIMARY KEY AUTO_INCREMENT

);

CREATE TABLE IF NOT EXISTS item_in_inventory (
    id INT PRIMARY KEY AUTO_INCREMENT,
    FK,
    FK
);