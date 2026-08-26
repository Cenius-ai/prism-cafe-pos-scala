# --- !Ups

-- Demo users (passwords: cenius, cashier, kitchen, admin — bcrypt hashed)
INSERT INTO users (username, email, password_hash, role) VALUES
  ('cenius',  'cenius@cenius.ai', '$2a$12$AWLH0gGpBavIIzx0JnH2jumvATKXWcqwlf/wHjXOxtJdVo3cOXNmS', 'admin'),
  ('maria',   'maria@prism.cafe', '$2a$12$zf/VsK.vkHv3FPM0DOJjLe0DrbWbAv.BZB6Cb5hUCdMrRJMBOt.oe', 'cashier'),
  ('james',   'james@prism.cafe', '$2a$12$zf/VsK.vkHv3FPM0DOJjLe0DrbWbAv.BZB6Cb5hUCdMrRJMBOt.oe', 'cashier'),
  ('chef_li', 'chef@prism.cafe',  '$2a$12$mdwahobQYPEFfb2iM1mWZOJCTPWp2PaL7xGdGR5WI1Elei4RuHma.', 'kitchen'),
  ('admin',   'admin@prism.cafe', '$2a$12$.eLkB1h3yoXEPSM0BFUMG.VDh5UuSxg3lY8UBZQ/xHnNr7UEGBz36', 'admin');

-- Menu categories
INSERT INTO menu_categories (name, sort_order) VALUES
  ('Espresso Bar', 0),
  ('Brewed Coffee', 1),
  ('Tea & Infusions', 2),
  ('Pastries', 3),
  ('Sandwiches', 4),
  ('Sweet Treats', 5);

-- Espresso Bar (category 1)
INSERT INTO menu_items (category_id, name, description, price_cents, active, sort_order) VALUES
  (1, 'Espresso', 'Double shot of our signature dark roast', 350, TRUE, 0),
  (1, 'Macchiato', 'Espresso marked with a dollop of steamed milk', 400, TRUE, 1),
  (1, 'Cortado', 'Equal parts espresso and warm milk', 425, TRUE, 2),
  (1, 'Cappuccino', 'Espresso with steamed milk and thick foam', 475, TRUE, 3),
  (1, 'Latte', 'Espresso with velvety steamed milk', 500, TRUE, 4),
  (1, 'Mocha', 'Espresso with dark chocolate and steamed milk', 550, TRUE, 5);

-- Brewed Coffee (category 2)
INSERT INTO menu_items (category_id, name, description, price_cents, active, sort_order) VALUES
  (2, 'Drip Coffee', 'House-blend filter coffee, brewed fresh every hour', 275, TRUE, 0),
  (2, 'Pour-Over', 'Single-origin bean, hand-poured to order', 450, TRUE, 1),
  (2, 'Cold Brew', '20-hour steeped, smooth and bold', 500, TRUE, 2),
  (2, 'Americano', 'Espresso lengthened with hot water', 375, TRUE, 3);

-- Tea & Infusions (category 3)
INSERT INTO menu_items (category_id, name, description, price_cents, active, sort_order) VALUES
  (3, 'Earl Grey', 'Classic bergamot black tea', 350, TRUE, 0),
  (3, 'Matcha Latte', 'Ceremonial-grade matcha with steamed milk', 525, TRUE, 1),
  (3, 'Chamomile', 'Whole-flower chamomile, caffeine-free', 325, TRUE, 2),
  (3, 'Chai Latte', 'House-spiced chai with steamed milk', 500, TRUE, 3);

-- Pastries (category 4)
INSERT INTO menu_items (category_id, name, description, price_cents, active, sort_order) VALUES
  (4, 'Butter Croissant', 'Flaky French-style croissant, baked daily', 425, TRUE, 0),
  (4, 'Almond Croissant', 'Croissant filled with almond cream and sliced almonds', 525, TRUE, 1),
  (4, 'Blueberry Muffin', 'Jumbo muffin with wild blueberries and streusel top', 400, TRUE, 2),
  (4, 'Cinnamon Roll', 'Swirled with brown sugar and cinnamon, cream cheese glaze', 475, TRUE, 3);

-- Sandwiches (category 5)
INSERT INTO menu_items (category_id, name, description, price_cents, active, sort_order) VALUES
  (5, 'Avocado Toast', 'Sourdough, smashed avocado, cherry tomato, radish, microgreens', 850, TRUE, 0),
  (5, 'Turkey Club', 'Roasted turkey, bacon, lettuce, tomato, aioli on ciabatta', 975, TRUE, 1),
  (5, 'Caprese Panini', 'Fresh mozzarella, tomato, basil, balsamic glaze on focaccia', 900, TRUE, 2),
  (5, 'Ham & Swiss', 'Black forest ham, Swiss cheese, Dijon on rye', 825, TRUE, 3);

-- Sweet Treats (category 6)
INSERT INTO menu_items (category_id, name, description, price_cents, active, sort_order) VALUES
  (6, 'Chocolate Chip Cookie', 'Giant cookie with dark chocolate chunks, sea salt', 350, TRUE, 0),
  (6, 'Brownie', 'Fudgy chocolate brownie with walnuts', 425, TRUE, 1),
  (6, 'Lemon Bar', 'Shortbread crust, tangy lemon curd, powdered sugar', 400, TRUE, 2),
  (6, 'Tiramisu Cup', 'Layered mascarpone, espresso-soaked ladyfingers, cocoa', 625, TRUE, 3);

-- Sample orders
INSERT INTO orders (cashier_id, status, table_number, created_at, closed_at) VALUES
  (2, 'active', 3,  DATEADD('MINUTE', -10, CURRENT_TIMESTAMP), NULL),
  (3, 'active', 7,  DATEADD('MINUTE', -5, CURRENT_TIMESTAMP),  NULL),
  (1, 'closed', 1,  DATEADD('HOUR', -1, CURRENT_TIMESTAMP),    DATEADD('MINUTE', -30, CURRENT_TIMESTAMP));

-- Order items for order 1 (active)
INSERT INTO order_items (order_id, menu_item_id, quantity, notes, prepared) VALUES
  (1, 1, 1, NULL, FALSE),
  (1, 4, 2, NULL, FALSE),
  (1, 15, 1, NULL, TRUE);

-- Order items for order 2 (active)
INSERT INTO order_items (order_id, menu_item_id, quantity, notes, prepared) VALUES
  (2, 6, 1, 'Extra hot', FALSE),
  (2, 11, 1, NULL, FALSE),
  (2, 19, 1, NULL, FALSE);

-- Order items for order 3 (closed)
INSERT INTO order_items (order_id, menu_item_id, quantity, notes, prepared) VALUES
  (3, 2, 1, NULL, TRUE),
  (3, 16, 2, NULL, TRUE),
  (3, 22, 1, NULL, TRUE);

# --- !Downs

DELETE FROM order_items;
DELETE FROM orders;
DELETE FROM menu_items;
DELETE FROM menu_categories;
DELETE FROM users;
