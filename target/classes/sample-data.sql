-- Sample Data for Cafe Manager
-- Note: Passwords are hashed using BCrypt
-- Default password for all users: "password123"

-- Insert sample users
-- Password hash for "password123": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO users (name, email, password, role) VALUES
('Admin User', 'admin@cafe.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
('John Doe', 'john@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER'),
('Jane Smith', 'jane@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER')
ON CONFLICT (email) DO NOTHING;

-- Insert sample foods
INSERT INTO foods (name, description, price, category, image_url) VALUES
('Caesar Salad', 'Fresh romaine lettuce with Caesar dressing, croutons, and parmesan cheese', 12.99, 'Salads', 'https://images.unsplash.com/photo-1546793665-c74683f339c1?w=400'),
('Margherita Pizza', 'Classic pizza with tomato sauce, mozzarella cheese, and fresh basil', 15.99, 'Pizza', 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=400'),
('Grilled Chicken', 'Tender grilled chicken breast served with vegetables and rice', 18.99, 'Main Course', 'https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=400'),
('Chocolate Cake', 'Rich chocolate cake with chocolate frosting', 8.99, 'Desserts', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=400'),
('Cappuccino', 'Espresso with steamed milk and foam', 4.99, 'Beverages', 'https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400'),
('Burger Deluxe', 'Beef patty with lettuce, tomato, cheese, and special sauce', 14.99, 'Burgers', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400'),
('Fish and Chips', 'Beer-battered fish with crispy fries and tartar sauce', 16.99, 'Main Course', 'https://images.unsplash.com/photo-1559339352-11d035aa65de?w=400'),
('Greek Salad', 'Mixed greens with feta cheese, olives, tomatoes, and Greek dressing', 11.99, 'Salads', 'https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?w=400'),
('Tiramisu', 'Classic Italian dessert with coffee and mascarpone', 9.99, 'Desserts', 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400'),
('Iced Latte', 'Espresso with cold milk and ice', 5.99, 'Beverages', 'https://images.unsplash.com/photo-1517487881594-2787fef5ebf7?w=400')
ON CONFLICT DO NOTHING;
