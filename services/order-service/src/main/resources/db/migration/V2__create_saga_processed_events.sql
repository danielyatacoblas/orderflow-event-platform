CREATE TABLE order_processed_events (
    id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL
);
