-- ON CONFLICT DO NOTHING + UNIQUE email -> safe to run on every startup
INSERT INTO students (name, email, department) VALUES ('Ravi Kumar', 'ravi@example.com', 'CSE') ON CONFLICT (email) DO NOTHING;
INSERT INTO students (name, email, department) VALUES ('Sneha Reddy', 'sneha@example.com', 'ECE') ON CONFLICT (email) DO NOTHING;
