CREATE TABLE IF NOT EXISTS country (
    code TEXT PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS city (
    code         TEXT PRIMARY KEY,
    name         TEXT NOT NULL,
    country_code TEXT NOT NULL REFERENCES country (code),
    is_capital   INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_city_country_code ON city (country_code);
