CREATE TABLE ring (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name    VARCHAR(255)     NOT NULL CHECK (btrim(name) <> ''),
    weight  DOUBLE PRECISION NOT NULL CHECK (weight > 0)
);

CREATE TABLE magic_city (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                VARCHAR(255) NOT NULL CHECK (btrim(name) <> ''),
    area                INTEGER      NOT NULL CHECK (area > 0),
    population          INTEGER      NOT NULL CHECK (population > 0),
    establishment_date  TIMESTAMP WITH TIME ZONE,
    governor            VARCHAR(20)  NOT NULL
                        CHECK (governor IN ('HOBBIT', 'ELF', 'HUMAN', 'GOLLUM')),
    capital             BOOLEAN      NOT NULL,
    population_density  BIGINT       CHECK (population_density IS NULL OR population_density > 0)
);

CREATE TABLE book_creature (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                  VARCHAR(255) NOT NULL CHECK (btrim(name) <> ''),
    coordinates_x         DOUBLE PRECISION NOT NULL CHECK (coordinates_x > -943),
    coordinates_y         BIGINT           NOT NULL CHECK (coordinates_y > -522),
    creation_date         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    age                   INTEGER CHECK (age IS NULL OR age > 0),
    creature_type         VARCHAR(20) NOT NULL
                          CHECK (creature_type IN ('HOBBIT', 'ELF', 'HUMAN', 'GOLLUM')),
    creature_location_id  BIGINT REFERENCES magic_city (id),
    attack_level          DOUBLE PRECISION NOT NULL CHECK (attack_level > 0),
    defense_level         BIGINT           NOT NULL CHECK (defense_level > 0),
    ring_id               BIGINT REFERENCES ring (id)
);

CREATE INDEX idx_creature_location ON book_creature (creature_location_id);
CREATE INDEX idx_creature_ring     ON book_creature (ring_id);
CREATE INDEX idx_creature_name     ON book_creature (name);