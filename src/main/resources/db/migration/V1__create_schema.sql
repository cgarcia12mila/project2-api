-- 01_create_schema.sql
-- Target: PostgreSQL 14+
BEGIN;

-- VAT rates (IVA)
CREATE TABLE vat_rates (
    id            SERIAL PRIMARY KEY,
    code          VARCHAR(20)  NOT NULL UNIQUE,
    rate_percent  NUMERIC(5,2) NOT NULL CHECK (rate_percent >= 0 AND rate_percent <= 100),
    description   VARCHAR(100) NOT NULL
);

-- Parent: shared product fields
CREATE TABLE products (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(150)  NOT NULL,
    description  TEXT,
    price        NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    image_url    VARCHAR(500),
    type         VARCHAR(20)   NOT NULL
                 CHECK (type IN ('course', 'book', 'manufactured', 'material')),
    vat_rate_id  INTEGER       NOT NULL REFERENCES vat_rates (id),
    -- Target for composite foreign keys from child tables
    CONSTRAINT uq_product_id_type UNIQUE (id, type)
);
CREATE INDEX idx_product_type     ON products (type);
CREATE INDEX idx_product_vat_rate ON products (vat_rate_id);

-- Child: course
CREATE TABLE courses (
    product_id        BIGINT      PRIMARY KEY,
    type              VARCHAR(20) NOT NULL DEFAULT 'course' CHECK (type = 'course'),
    duration_minutes  INTEGER     NOT NULL CHECK (duration_minutes > 0),
    CONSTRAINT fk_course_product FOREIGN KEY (product_id, type)
        REFERENCES products (id, type) ON DELETE CASCADE
);

-- Child: book
CREATE TABLE books (
    product_id  BIGINT       PRIMARY KEY,
    type        VARCHAR(20)  NOT NULL DEFAULT 'book' CHECK (type = 'book'),
    editorial   VARCHAR(150) NOT NULL,
    isbn        VARCHAR(20)  NOT NULL UNIQUE,
    CONSTRAINT fk_book_product FOREIGN KEY (product_id, type)
        REFERENCES products (id, type) ON DELETE CASCADE
);

-- Child: manufactured product
CREATE TABLE manufactured_products (
    product_id    BIGINT        PRIMARY KEY,
    type          VARCHAR(20)   NOT NULL DEFAULT 'manufactured' CHECK (type = 'manufactured'),
    weight_grams  NUMERIC(10,2) NOT NULL CHECK (weight_grams > 0),
    length_cm     NUMERIC(8,2)  NOT NULL CHECK (length_cm > 0),
    width_cm      NUMERIC(8,2)  NOT NULL CHECK (width_cm > 0),
    height_cm     NUMERIC(8,2)  NOT NULL CHECK (height_cm > 0),
    CONSTRAINT fk_manufactured_product FOREIGN KEY (product_id, type)
        REFERENCES products (id, type) ON DELETE CASCADE
);

-- Child: material
CREATE TABLE materials (
    product_id    BIGINT        PRIMARY KEY,
    type          VARCHAR(20)   NOT NULL DEFAULT 'material' CHECK (type = 'material'),
    weight_grams  NUMERIC(10,2) NOT NULL CHECK (weight_grams > 0),
    CONSTRAINT fk_material_product FOREIGN KEY (product_id, type)
        REFERENCES products (id, type) ON DELETE CASCADE
);

-- Order header
CREATE TABLE orders (
    id          BIGSERIAL PRIMARY KEY,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    subtotal    NUMERIC(10,2) NOT NULL CHECK (subtotal >= 0),
    vat_total   NUMERIC(10,2) NOT NULL CHECK (vat_total >= 0),
    total       NUMERIC(10,2) NOT NULL CHECK (total >= 0),
    CONSTRAINT chk_orders_total CHECK (total = subtotal + vat_total)
);
CREATE INDEX idx_orders_created_at ON orders (created_at);

-- Order lines (snapshot of price and VAT at purchase time)
CREATE TABLE order_lines (
    id                BIGSERIAL PRIMARY KEY,
    order_id          BIGINT        NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id        BIGINT        NOT NULL REFERENCES products (id),
    quantity          INTEGER       NOT NULL CHECK (quantity > 0),
    unit_price        NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),
    vat_rate_percent  NUMERIC(5,2)  NOT NULL CHECK (vat_rate_percent >= 0),
    line_subtotal     NUMERIC(10,2) NOT NULL CHECK (line_subtotal >= 0),
    line_vat          NUMERIC(10,2) NOT NULL CHECK (line_vat >= 0),
    CONSTRAINT uq_order_line_product UNIQUE (order_id, product_id),
    CONSTRAINT chk_line_subtotal CHECK (line_subtotal = ROUND(quantity * unit_price, 2)),
    CONSTRAINT chk_line_vat CHECK (line_vat = ROUND(line_subtotal * vat_rate_percent / 100, 2))
);
CREATE INDEX idx_order_line_order   ON order_lines (order_id);
CREATE INDEX idx_order_line_product ON order_lines (product_id);

COMMIT;