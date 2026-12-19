INSERT INTO student_records (full_name, email, department) VALUES ('Ravi Kumar', 'ravi@example.com', 'CSE') ON CONFLICT (email) DO NOTHING;
INSERT INTO student_records (full_name, email, department) VALUES ('Sneha Reddy', 'sneha@example.com', 'ECE') ON CONFLICT (email) DO NOTHING;
INSERT INTO student_records (full_name, email, department) VALUES ('Anil Verma', 'anil@example.com', 'CSE') ON CONFLICT (email) DO NOTHING;
INSERT INTO student_records (full_name, email, department) VALUES ('Priya Nair', 'priya@example.com', 'IT') ON CONFLICT (email) DO NOTHING;
