-- =========================================================
-- FoodExpress - Online Food Ordering System
-- Database Schema + Seed Data (MySQL 5.7+ / 8.x)
-- =========================================================

DROP DATABASE IF EXISTS food_ordering_system;
CREATE DATABASE food_ordering_system;
USE food_ordering_system;

-- ---------------------------------------------------------
-- USERS  (customers + admin)
-- ---------------------------------------------------------
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    phone          VARCHAR(15),
    address        VARCHAR(255),
    password_hash  VARCHAR(255) NOT NULL,
    salt           VARCHAR(64)  NOT NULL,
    role           ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------
-- RESTAURANTS (Hotels)
-- ---------------------------------------------------------
CREATE TABLE restaurants (
    restaurant_id     INT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(120) NOT NULL,
    cuisine_type      VARCHAR(120) NOT NULL,
    address           VARCHAR(255) NOT NULL,
    rating            DECIMAL(2,1) DEFAULT 4.0,
    delivery_time_min INT DEFAULT 30,
    image_emoji       VARCHAR(10) DEFAULT '🍽️',
    is_active         BOOLEAN DEFAULT TRUE
);

-- ---------------------------------------------------------
-- MENU ITEMS
-- ---------------------------------------------------------
CREATE TABLE menu_items (
    item_id        INT AUTO_INCREMENT PRIMARY KEY,
    restaurant_id  INT NOT NULL,
    name           VARCHAR(120) NOT NULL,
    description    VARCHAR(255),
    price          DECIMAL(10,2) NOT NULL,
    category       VARCHAR(60) DEFAULT 'Main Course',
    is_veg         BOOLEAN DEFAULT TRUE,
    is_available   BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(restaurant_id) ON DELETE CASCADE
);

-- ---------------------------------------------------------
-- ORDERS
-- ---------------------------------------------------------
CREATE TABLE orders (
    order_id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id           INT NOT NULL,
    restaurant_id     INT NOT NULL,
    order_date        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    delivery_address  VARCHAR(255),
    subtotal          DECIMAL(10,2) NOT NULL,
    tax               DECIMAL(10,2) NOT NULL,
    delivery_fee      DECIMAL(10,2) NOT NULL,
    total_amount      DECIMAL(10,2) NOT NULL,
    payment_method    VARCHAR(20),
    transaction_id    VARCHAR(50),
    payment_status    VARCHAR(20) DEFAULT 'PENDING',
    order_status      VARCHAR(30) DEFAULT 'PLACED',
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(restaurant_id)
);

-- ---------------------------------------------------------
-- ORDER ITEMS
-- ---------------------------------------------------------
CREATE TABLE order_items (
    order_item_id  INT AUTO_INCREMENT PRIMARY KEY,
    order_id       INT NOT NULL,
    item_id        INT,
    item_name      VARCHAR(120) NOT NULL,
    quantity       INT NOT NULL,
    price          DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- =========================================================
-- SEED DATA
-- =========================================================

-- Admin account -> login email: admin@foodexpress.com | password: admin123
-- Hash = SHA-256(password + salt), matching util.PasswordUtil in the Java app.
INSERT INTO users (full_name, email, phone, address, password_hash, salt, role)
VALUES ('System Admin', 'admin@foodexpress.com', '9999999999', 'HQ Office',
        '222a9cda36066e189a61c5a04d394447c08f3ee36e9daa60b69f4ca1c79059b9', 'demoSaltAdmin123', 'ADMIN');

-- Restaurants (Hotels)
INSERT INTO restaurants (name, cuisine_type, address, rating, delivery_time_min, image_emoji) VALUES
('Spice Villa',            'North Indian, Mughlai',        'MG Road, Bengaluru',        4.3, 35, '🍛'),
('Pizza Planet',           'Italian, Pizza, Fast Food',     'Indiranagar, Bengaluru',    4.1, 25, '🍕'),
('Dragon Wok',             'Chinese, Asian',                'Koramangala, Bengaluru',    4.4, 30, '🥡'),
('South Spice',            'South Indian, Andhra',          'Jayanagar, Bengaluru',      4.6, 20, '🥘'),
('Burger Hub',             'American, Burgers, Fast Food',  'HSR Layout, Bengaluru',     4.0, 20, '🍔'),
('Sweet Treats Bakery',    'Desserts, Bakery',              'Whitefield, Bengaluru',     4.5, 25, '🍰'),
('Kerala Kitchen',         'Kerala, Seafood',               'Malleshwaram, Bengaluru',   4.5, 35, '🐟'),
('Punjabi Tadka',          'Punjabi, North Indian, Tandoor','Rajajinagar, Bengaluru',    4.4, 30, '🫓'),
('Sushi Samurai',          'Japanese, Sushi, Asian',        'Indiranagar, Bengaluru',    4.6, 40, '🍣'),
('Taco Fiesta',            'Mexican, Tex-Mex',              'Koramangala, Bengaluru',    4.2, 25, '🌮'),
('Mediterraneo',           'Mediterranean, Lebanese',       'Church Street, Bengaluru',  4.5, 30, '🥙'),
('Thai Orchid',            'Thai, Asian',                   'BTM Layout, Bengaluru',     4.3, 35, '🍜'),
('The Waffle House',       'Breakfast, Cafe, Waffles',      'Indiranagar, Bengaluru',    4.4, 20, '🧇'),
('Healthy Bowl Co',        'Salads, Healthy, Continental',  'HSR Layout, Bengaluru',     4.2, 20, '🥗');

-- Menu items: Spice Villa (restaurant_id = 1)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(1, 'Butter Chicken',        'Creamy tomato gravy with tender chicken',      289.00, 'Main Course', FALSE),
(1, 'Paneer Butter Masala',  'Cottage cheese in rich butter gravy',          249.00, 'Main Course', TRUE),
(1, 'Chicken Biryani',       'Fragrant basmati rice with spiced chicken',    259.00, 'Rice & Biryani', FALSE),
(1, 'Veg Biryani',           'Basmati rice with mixed vegetables & spices',  199.00, 'Rice & Biryani', TRUE),
(1, 'Garlic Naan',           'Tandoor baked bread with garlic butter',        59.00, 'Breads', TRUE),
(1, 'Gulab Jamun (2 pcs)',   'Soft milk dumplings in sugar syrup',            79.00, 'Desserts', TRUE);

-- Menu items: Pizza Planet (restaurant_id = 2)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(2, 'Margherita Pizza',      'Classic cheese and tomato pizza',              229.00, 'Pizza', TRUE),
(2, 'Farmhouse Pizza',       'Loaded with fresh vegetables and cheese',      299.00, 'Pizza', TRUE),
(2, 'Pepperoni Pizza',       'Classic pepperoni with mozzarella',            349.00, 'Pizza', FALSE),
(2, 'Garlic Bread',          'Toasted bread with garlic butter & herbs',     129.00, 'Sides', TRUE),
(2, 'Pasta Alfredo',         'Creamy white sauce pasta',                     219.00, 'Pasta', TRUE),
(2, 'Choco Lava Cake',       'Molten chocolate cake with a gooey center',    109.00, 'Desserts', TRUE);

-- Menu items: Dragon Wok (restaurant_id = 3)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(3, 'Veg Hakka Noodles',     'Wok tossed noodles with vegetables',           179.00, 'Noodles', TRUE),
(3, 'Chicken Manchurian',    'Fried chicken tossed in tangy sauce',          239.00, 'Starters', FALSE),
(3, 'Veg Spring Rolls',      'Crispy rolls stuffed with vegetables',         159.00, 'Starters', TRUE),
(3, 'Chilli Paneer',         'Cottage cheese tossed in spicy sauce',         219.00, 'Starters', TRUE),
(3, 'Chicken Fried Rice',    'Wok fried rice with chicken and egg',          229.00, 'Rice', FALSE),
(3, 'Schezwan Noodles',      'Spicy Schezwan sauce tossed noodles',          199.00, 'Noodles', TRUE);

-- Menu items: South Spice (restaurant_id = 4)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(4, 'Masala Dosa',           'Crispy rice crepe with spiced potato filling',  99.00, 'Breakfast', TRUE),
(4, 'Idli Sambar (4 pcs)',   'Steamed rice cakes with sambar & chutney',       69.00, 'Breakfast', TRUE),
(4, 'Andhra Chicken Curry',  'Spicy chicken curry, Andhra style',            269.00, 'Main Course', FALSE),
(4, 'Curd Rice',             'Comforting rice tempered with curd & spices',   89.00, 'Rice', TRUE),
(4, 'Filter Coffee',         'Traditional South Indian filter coffee',        49.00, 'Beverages', TRUE),
(4, 'Mysore Pak',            'Traditional ghee based sweet',                  89.00, 'Desserts', TRUE);

-- Menu items: Burger Hub (restaurant_id = 5)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(5, 'Classic Veg Burger',    'Crispy veg patty with lettuce & sauces',       129.00, 'Burgers', TRUE),
(5, 'Chicken Zinger Burger', 'Crispy fried chicken burger',                  179.00, 'Burgers', FALSE),
(5, 'Cheesy Fries',          'Golden fries loaded with cheese sauce',        139.00, 'Sides', TRUE),
(5, 'Peri Peri Fries',       'Crispy fries tossed in peri peri spice',       119.00, 'Sides', TRUE),
(5, 'Chocolate Shake',       'Thick chocolate milkshake',                    149.00, 'Beverages', TRUE),
(5, 'Grilled Chicken Wrap',  'Grilled chicken with veggies in a wrap',       159.00, 'Wraps', FALSE);

-- Menu items: Sweet Treats Bakery (restaurant_id = 6)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(6, 'Red Velvet Cake Slice', 'Rich red velvet with cream cheese frosting',   139.00, 'Cakes', TRUE),
(6, 'Chocolate Truffle Cake','Decadent chocolate cake slice',                149.00, 'Cakes', TRUE),
(6, 'Croissant',             'Buttery, flaky French pastry',                  79.00, 'Pastries', TRUE),
(6, 'Blueberry Muffin',      'Soft muffin loaded with blueberries',           89.00, 'Pastries', TRUE),
(6, 'Cold Coffee',           'Chilled coffee blended with ice cream',        129.00, 'Beverages', TRUE),
(6, 'Assorted Cookies (6pc)','Butter, choco-chip & oatmeal cookies',         159.00, 'Cookies', TRUE);

-- Menu items: Kerala Kitchen (restaurant_id = 7)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(7, 'Kerala Fish Curry',     'Tangy coconut based fish curry',               299.00, 'Main Course', FALSE),
(7, 'Appam with Stew',       'Soft rice pancakes with veg/egg stew',         189.00, 'Main Course', TRUE),
(7, 'Prawn Roast',           'Spicy pan roasted prawns, Kerala style',       329.00, 'Main Course', FALSE),
(7, 'Kerala Parotta (2 pcs)','Flaky layered flatbread',                       59.00, 'Breads', TRUE),
(7, 'Beef Fry',              'Slow cooked spiced beef fry',                  319.00, 'Main Course', FALSE),
(7, 'Payasam',               'Traditional sweet rice & jaggery pudding',      99.00, 'Desserts', TRUE);

-- Menu items: Punjabi Tadka (restaurant_id = 8)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(8, 'Amritsari Chole Bhature','Spiced chickpeas with fried bread',           199.00, 'Main Course', TRUE),
(8, 'Sarson Ka Saag',        'Mustard greens curry with makki roti',         219.00, 'Main Course', TRUE),
(8, 'Tandoori Chicken (Half)','Char-grilled marinated chicken',              289.00, 'Starters', FALSE),
(8, 'Dal Makhani',           'Slow-cooked black lentils in butter & cream',  189.00, 'Main Course', TRUE),
(8, 'Lachha Paratha',        'Multi-layered crispy flatbread',                49.00, 'Breads', TRUE),
(8, 'Lassi (Sweet)',         'Chilled churned yogurt drink',                  79.00, 'Beverages', TRUE);

-- Menu items: Sushi Samurai (restaurant_id = 9)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(9, 'California Roll (8 pcs)','Crab, avocado & cucumber roll',               349.00, 'Sushi', FALSE),
(9, 'Veg Tempura Udon',      'Thick noodles in broth with crispy tempura',   289.00, 'Noodles', TRUE),
(9, 'Salmon Nigiri (4 pcs)', 'Fresh salmon over pressed rice',               399.00, 'Sushi', FALSE),
(9, 'Vegetable Gyoza (6pcs)','Pan fried dumplings with dipping sauce',       219.00, 'Starters', TRUE),
(9, 'Chicken Teriyaki Bowl', 'Grilled chicken glazed in teriyaki sauce',     309.00, 'Rice Bowls', FALSE),
(9, 'Miso Soup',             'Traditional soybean paste soup',               129.00, 'Soups', TRUE);

-- Menu items: Taco Fiesta (restaurant_id = 10)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(10, 'Chicken Tacos (3 pcs)','Soft tacos with spiced chicken & salsa',       219.00, 'Tacos', FALSE),
(10, 'Veg Burrito Bowl',     'Rice, beans, corn, salsa & guacamole',         239.00, 'Bowls', TRUE),
(10, 'Nachos Supreme',       'Loaded nachos with cheese, jalapenos & salsa', 199.00, 'Sides', TRUE),
(10, 'Beef Quesadilla',      'Grilled tortilla stuffed with beef & cheese',  249.00, 'Mains', FALSE),
(10, 'Churros (5 pcs)',      'Fried dough with cinnamon sugar & chocolate',  139.00, 'Desserts', TRUE),
(10, 'Horchata',             'Chilled cinnamon rice milk drink',             109.00, 'Beverages', TRUE);

-- Menu items: Mediterraneo (restaurant_id = 11)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(11, 'Chicken Shawarma Plate','Grilled chicken with rice, salad & hummus',   279.00, 'Mains', FALSE),
(11, 'Falafel Wrap',         'Crispy falafel with tahini in pita bread',     189.00, 'Wraps', TRUE),
(11, 'Hummus with Pita',     'Creamy chickpea dip with warm pita bread',     159.00, 'Starters', TRUE),
(11, 'Greek Salad',          'Feta, olives, cucumber & tomato salad',        199.00, 'Salads', TRUE),
(11, 'Lamb Kebab Skewers',   'Char-grilled spiced lamb skewers',             319.00, 'Mains', FALSE),
(11, 'Baklava (3 pcs)',      'Layered filo pastry with nuts & honey',        129.00, 'Desserts', TRUE);

-- Menu items: Thai Orchid (restaurant_id = 12)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(12, 'Pad Thai',             'Stir fried rice noodles with tamarind sauce',  259.00, 'Noodles', TRUE),
(12, 'Green Curry Chicken',  'Coconut based Thai green curry with chicken',  289.00, 'Main Course', FALSE),
(12, 'Tom Yum Soup',         'Spicy & sour Thai soup with mushrooms',        199.00, 'Soups', TRUE),
(12, 'Thai Basil Fried Rice','Fragrant fried rice with holy basil',          229.00, 'Rice', TRUE),
(12, 'Chicken Satay (4 pcs)','Grilled skewers with peanut sauce',            219.00, 'Starters', FALSE),
(12, 'Mango Sticky Rice',    'Sweet sticky rice with fresh mango',           149.00, 'Desserts', TRUE);

-- Menu items: The Waffle House (restaurant_id = 13)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(13, 'Classic Belgian Waffle','Crispy waffle with maple syrup & butter',     159.00, 'Waffles', TRUE),
(13, 'Nutella Banana Waffle','Waffle topped with Nutella & fresh banana',    189.00, 'Waffles', TRUE),
(13, 'Eggs Benedict',        'Poached eggs on English muffin with hollandaise',219.00,'Breakfast', FALSE),
(13, 'Avocado Toast',        'Sourdough toast with smashed avocado',         179.00, 'Breakfast', TRUE),
(13, 'Pancake Stack',        'Fluffy pancakes with berries & syrup',         169.00, 'Breakfast', TRUE),
(13, 'Cappuccino',           'Espresso with steamed milk foam',               99.00, 'Beverages', TRUE);

-- Menu items: Healthy Bowl Co (restaurant_id = 14)
INSERT INTO menu_items (restaurant_id, name, description, price, category, is_veg) VALUES
(14, 'Quinoa Buddha Bowl',   'Quinoa, roasted veggies, chickpeas & tahini',  259.00, 'Bowls', TRUE),
(14, 'Grilled Chicken Salad','Mixed greens with grilled chicken & vinaigrette',249.00,'Salads', FALSE),
(14, 'Avocado Kale Smoothie','Blended avocado, kale, banana & almond milk',  149.00, 'Beverages', TRUE),
(14, 'Paneer Tikka Bowl',    'Grilled paneer with brown rice & greens',      229.00, 'Bowls', TRUE),
(14, 'Sweet Potato Fries',   'Baked sweet potato fries with dip',            139.00, 'Sides', TRUE),
(14, 'Protein Overnight Oats','Oats with chia, berries & peanut butter',     129.00, 'Breakfast', TRUE);
