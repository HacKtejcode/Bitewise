-- ==============================================================================
-- BiteWise — Cloud-Based Food Court Price Comparison System
-- Supabase PostgreSQL DDL Schema with Multi-Role Authentication & RLS
-- Portfolio Deliverable for Cloud Computing Architecture
-- ==============================================================================

-- 1. Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. Drop existing tables if re-running
DROP TABLE IF EXISTS favorites CASCADE;
DROP TABLE IF EXISTS offers CASCADE;
DROP TABLE IF EXISTS menu_items CASCADE;
DROP TABLE IF EXISTS vendors CASCADE;
DROP TABLE IF EXISTS malls CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 3. Users Table (Multi-Role Authentication)
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL, -- 'MALL_ADMIN', 'FOOD_VENDOR', 'CUSTOMER'
    mall_id UUID,
    vendor_id UUID,
    proposed_stall_name VARCHAR(255),
    proposed_cuisine VARCHAR(100),
    status VARCHAR(50) DEFAULT 'ACTIVE', -- 'ACTIVE', 'PENDING_APPROVAL', 'REJECTED'
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Malls Table
CREATE TABLE malls (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    location VARCHAR(255) NOT NULL,
    food_court_floor VARCHAR(50) NOT NULL,
    total_stalls INT DEFAULT 0,
    operating_hours VARCHAR(100) NOT NULL,
    image_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Food Court Stalls (Vendors) Table
CREATE TABLE vendors (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    mall_id UUID REFERENCES malls(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    stall_number VARCHAR(50) NOT NULL,
    cuisine VARCHAR(100) NOT NULL,
    rating NUMERIC(2,1) DEFAULT 4.5,
    review_count INT DEFAULT 0,
    current_wait_minutes INT DEFAULT 10,
    crowd_level VARCHAR(20) DEFAULT 'MODERATE', -- LOW, MODERATE, PEAK
    logo_url TEXT,
    is_open BOOLEAN DEFAULT TRUE,
    map_x INT DEFAULT 1,
    map_y INT DEFAULT 1,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Menu Items Table
CREATE TABLE menu_items (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    vendor_id UUID REFERENCES vendors(id) ON DELETE CASCADE,
    mall_id UUID REFERENCES malls(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price NUMERIC(10,2) NOT NULL,
    discount_price NUMERIC(10,2),
    dietary_type VARCHAR(20) NOT NULL, -- VEG, NON_VEG, VEGAN, JAIN, GLUTEN_FREE
    portion_weight_grams INT DEFAULT 250,
    calories INT DEFAULT 450,
    prep_time_minutes INT DEFAULT 10,
    rating NUMERIC(2,1) DEFAULT 4.5,
    category VARCHAR(100) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Promotional Offers Table
CREATE TABLE offers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    vendor_id UUID REFERENCES vendors(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    promo_code VARCHAR(50),
    discount_percent INT DEFAULT 15,
    min_order_amount NUMERIC(10,2) DEFAULT 0,
    valid_until TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 8. User Favorites Table
CREATE TABLE favorites (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    item_id UUID REFERENCES menu_items(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 9. Foreign Keys on Users
ALTER TABLE users ADD CONSTRAINT fk_user_mall FOREIGN KEY (mall_id) REFERENCES malls(id) ON DELETE SET NULL;
ALTER TABLE users ADD CONSTRAINT fk_user_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE SET NULL;

-- 10. Performance Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_vendors_mall ON vendors(mall_id);
CREATE INDEX idx_menu_items_mall ON menu_items(mall_id);
CREATE INDEX idx_menu_items_vendor ON menu_items(vendor_id);
CREATE INDEX idx_menu_items_dietary ON menu_items(dietary_type);
CREATE INDEX idx_menu_items_price ON menu_items(price);

-- 11. Row Level Security (RLS) Policies
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE malls ENABLE ROW LEVEL SECURITY;
ALTER TABLE vendors ENABLE ROW LEVEL SECURITY;
ALTER TABLE menu_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE offers ENABLE ROW LEVEL SECURITY;
ALTER TABLE favorites ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Public Read Malls" ON malls FOR SELECT USING (true);
CREATE POLICY "Public Read Vendors" ON vendors FOR SELECT USING (true);
CREATE POLICY "Public Read Menu Items" ON menu_items FOR SELECT USING (true);
CREATE POLICY "Public Read Offers" ON offers FOR SELECT USING (true);

-- User table access
CREATE POLICY "Self Read Users" ON users FOR SELECT USING (auth.uid() = id);
CREATE POLICY "Mall Admin Review Vendors" ON users FOR ALL 
    USING (EXISTS (SELECT 1 FROM users u WHERE u.id = auth.uid() AND u.role = 'MALL_ADMIN'));

-- Vendor menu management
CREATE POLICY "Vendors Edit Own Menu" ON menu_items FOR ALL
    USING (EXISTS (SELECT 1 FROM users u WHERE u.id = auth.uid() AND u.vendor_id = menu_items.vendor_id));

-- ==============================================================================
-- Seed Data: Malls, Initial Users & Vendors
-- ==============================================================================
INSERT INTO malls (id, name, city, location, food_court_floor, total_stalls, operating_hours)
VALUES 
('d3b07384-d113-4d44-9642-998822110001', 'Grand Galleria Food Court', 'Metro Central', 'Level 4, Sky Atrium, Downtown', 'Level 4 (Zone A & B)', 18, '10:30 AM – 11:00 PM'),
('d3b07384-d113-4d44-9642-998822110002', 'Pacific Bay Atrium', 'Marina Promenade', '3rd Floor, Ocean Wing', 'Level 3', 14, '11:00 AM – 10:30 PM');

INSERT INTO users (id, name, email, password_hash, role, mall_id, status)
VALUES
('00000000-0000-0000-0000-000000000001', 'Mall Operations Admin', 'admin@grandgalleria.com', 'admin123', 'MALL_ADMIN', 'd3b07384-d113-4d44-9642-998822110001', 'ACTIVE'),
('00000000-0000-0000-0000-000000000002', 'Alex Diner', 'alex@bitewise.com', 'customer123', 'CUSTOMER', NULL, 'ACTIVE');

INSERT INTO vendors (id, mall_id, name, stall_number, cuisine, rating, review_count, current_wait_minutes, crowd_level, map_x, map_y)
VALUES
('a1111111-1111-1111-1111-111111111111', 'd3b07384-d113-4d44-9642-998822110001', 'Biryani & Spice Co.', 'FC-101', 'Awadhi & Hyderabadi', 4.7, 1240, 8, 'MODERATE', 1, 1),
('a2222222-2222-2222-2222-222222222222', 'd3b07384-d113-4d44-9642-998822110001', 'Burger Haven & Shakes', 'FC-102', 'American Gourmet', 4.5, 890, 4, 'LOW', 2, 1);

INSERT INTO users (id, name, email, password_hash, role, mall_id, vendor_id, status)
VALUES
('00000000-0000-0000-0000-000000000003', 'Chef Tariq', 'vendor@biryanispice.com', 'vendor123', 'FOOD_VENDOR', 'd3b07384-d113-4d44-9642-998822110001', 'a1111111-1111-1111-1111-111111111111', 'ACTIVE');
