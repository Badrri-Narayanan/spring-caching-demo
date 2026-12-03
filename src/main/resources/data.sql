INSERT OR IGNORE INTO country (code, name) VALUES
    ('IN', 'India'),
    ('US', 'United States'),
    ('GB', 'United Kingdom'),
    ('FR', 'France'),
    ('JP', 'Japan'),
    ('DE', 'Germany');

INSERT OR IGNORE INTO city (code, name, country_code, is_capital) VALUES
    ('DEL', 'New Delhi', 'IN', 1),
    ('BOM', 'Mumbai', 'IN', 0),
    ('BLR', 'Bengaluru', 'IN', 0),
    ('MAA', 'Chennai', 'IN', 0),
    ('WAS', 'Washington, D.C.', 'US', 1),
    ('NYC', 'New York', 'US', 0),
    ('SFO', 'San Francisco', 'US', 0),
    ('LON', 'London', 'GB', 1),
    ('MAN', 'Manchester', 'GB', 0),
    ('PAR', 'Paris', 'FR', 1),
    ('LYS', 'Lyon', 'FR', 0),
    ('TYO', 'Tokyo', 'JP', 1),
    ('OSA', 'Osaka', 'JP', 0),
    ('BER', 'Berlin', 'DE', 1),
    ('MUC', 'Munich', 'DE', 0);
