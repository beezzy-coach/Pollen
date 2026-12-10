-- Schéma initial de Pollen. Une migration = un fichier, jamais modifié après fusion dans main.

CREATE TABLE commune (
    id           BIGSERIAL PRIMARY KEY,
    insee_code   VARCHAR(5)   NOT NULL UNIQUE,
    name         VARCHAR(120) NOT NULL,
    postal_code  VARCHAR(5)   NOT NULL,
    latitude     DOUBLE PRECISION NOT NULL,
    longitude    DOUBLE PRECISION NOT NULL
);

CREATE TABLE app_user (
    id               BIGSERIAL PRIMARY KEY,
    email            VARCHAR(254) NOT NULL UNIQUE,
    display_name     VARCHAR(80)  NOT NULL,
    commune_id       BIGINT REFERENCES commune (id),
    alert_threshold  INT          NOT NULL DEFAULT 3 CHECK (alert_threshold BETWEEN 1 AND 5),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE user_allergy (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    taxon        VARCHAR(20) NOT NULL,
    sensitivity  VARCHAR(10) NOT NULL,
    UNIQUE (user_id, taxon)
);

-- Concentration moyenne journalière d'un pollen dans une commune (grains/m³).
CREATE TABLE pollen_observation (
    id             BIGSERIAL PRIMARY KEY,
    commune_id     BIGINT      NOT NULL REFERENCES commune (id) ON DELETE CASCADE,
    day            DATE        NOT NULL,
    taxon          VARCHAR(20) NOT NULL,
    concentration  DOUBLE PRECISION NOT NULL CHECK (concentration >= 0),
    UNIQUE (commune_id, day, taxon)
);

-- Météo et ozone du jour dans une commune.
CREATE TABLE weather_observation (
    id            BIGSERIAL PRIMARY KEY,
    commune_id    BIGINT NOT NULL REFERENCES commune (id) ON DELETE CASCADE,
    day           DATE   NOT NULL,
    ozone_max     DOUBLE PRECISION,
    rain_mm       DOUBLE PRECISION,
    wind_max_kmh  DOUBLE PRECISION,
    UNIQUE (commune_id, day)
);

CREATE INDEX idx_pollen_commune_day ON pollen_observation (commune_id, day);
