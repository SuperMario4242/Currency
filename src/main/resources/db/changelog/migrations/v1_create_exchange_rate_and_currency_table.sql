CREATE TABLE exchange_rate
(
    id              BIGSERIAL PRIMARY KEY,
    from_currency   VARCHAR(3)      NOT NULL,
    to_currency VARCHAR(3)      NOT NULL,
    rate            DECIMAL(15, 10) NOT NULL,
    timestamp       TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE TABLE currency
(
    id         SERIAL PRIMARY KEY,
    currency   VARCHAR(3) NOT NULL,
    created_at TIMESTAMP  NOT NULL DEFAULT now()
)