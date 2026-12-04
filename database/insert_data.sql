USE academic_erp;

-- OAuth user roles (replace student.user@gmail.com and admin.user@gmail.com with your real emails)
INSERT INTO app_users (email, role) VALUES
('student.user@gmail.com', 'ROLE_STUDENT'),
('nikhil.joshi@example.com', 'ROLE_STUDENT'),
('sneha.iyer@example.com', 'ROLE_STUDENT'),
('arjun.mehta@example.com', 'ROLE_STUDENT'),
('priya.nair@example.com', 'ROLE_STUDENT'),
('rohit.verma@example.com', 'ROLE_STUDENT'),
('divya.kapoor@example.com', 'ROLE_STUDENT'),
('varun.patel@example.com', 'ROLE_STUDENT'),
('admin.user@gmail.com', 'ROLE_ADMIN'),
('placement.coordinator@example.com', 'ROLE_ADMIN'),
('outreach.lead@example.com', 'ROLE_ADMIN');

INSERT INTO Domains (domain_id, program, batch, capacity, qualification) VALUES
(1, 'M.Tech CSE', '2026', 150, 'B.Tech / B.E.'),
(2, 'iM.Tech CSE', '2022', 120, '10+2'),
(3, 'M.Tech ECE', '2026', 80, 'B.Tech / B.E.');

INSERT INTO Specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
(1, 'AIML', 'Artificial Intelligence & Machine Learning', 'Focus on ML, DL, and AI systems', 2026, 20),
(2, 'TS', 'Theory & Systems', 'Focus on Distributed Systems, OS, and Algorithms', 2026, 20);

INSERT INTO Grades (grade_id, letter_grade, grade_points, comment) VALUES
(1, 'A', 4.00, 'Excellent'),
(2, 'A-', 3.70, 'Very Good'),
(3, 'B+', 3.40, 'Good'),
(4, 'B', 3.00, 'Average'),
(5, 'B-', 2.70, 'Below Average');

INSERT INTO Courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
(1, 'CS511', 'Algorithms', 'Design and Analysis of Algorithms', 2026, 'Term 1', 'Dr. Rao', 4, 150),
(2, 'CS512', 'Machine Learning', 'Statistical Machine Learning', 2026, 'Term 1', 'Dr. Menon', 4, 120),
(3, 'CS513', 'Software Systems', 'Enterprise Software Development', 2026, 'Term 1', 'Dr. Nair', 4, 150),
(4, 'CS514', 'Distributed Systems', 'Consensus, replication, and fault-tolerant systems', 2026, 'Term 2', 'Dr. Kulkarni', 4, 120),
(5, 'EC501', 'Embedded Architecture', 'Real-time microcontrollers and firmware design', 2026, 'Term 1', 'Dr. Subramanian', 4, 80);

-- Student 1 email must match the primary ROLE_STUDENT email in app_users
INSERT INTO Students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
(1, 'MT2026001', 'Karthik', 'Reddy', 'student.user@gmail.com', '/uploads/photos/MT2026001.jpg', 3.90, 12, 2028, 1, 1),
(2, 'MT2026002', 'Nikhil', 'Joshi', 'nikhil.joshi@example.com', '/uploads/photos/MT2026002.jpg', 3.20, 8, 2028, 3, 2),
(3, 'MT2026003', 'Sneha', 'Iyer', 'sneha.iyer@example.com', '/uploads/photos/MT2026003.jpg', 4.00, 12, 2028, 1, 1),
(4, 'MT2026004', 'Arjun', 'Mehta', 'arjun.mehta@example.com', '/uploads/photos/MT2026004.jpg', 3.60, 12, 2028, 1, 2),
(5, 'IMT2022001', 'Priya', 'Nair', 'priya.nair@example.com', '/uploads/photos/IMT2022001.jpg', 3.70, 12, 2027, 2, 1),
(6, 'IMT2022002', 'Rohit', 'Verma', 'rohit.verma@example.com', '/uploads/photos/IMT2022002.jpg', 3.40, 12, 2027, 2, 2),
(7, 'MT2026005', 'Divya', 'Kapoor', 'divya.kapoor@example.com', '/uploads/photos/MT2026005.jpg', 3.85, 8, 2028, 3, 2),
(8, 'MT2026006', 'Varun', 'Patel', 'varun.patel@example.com', '/uploads/photos/MT2026006.jpg', 2.85, 8, 2028, 3, 1);

INSERT INTO Student_Courses (student_id, course_id, grade_id, comments) VALUES
(1, 1, 1, 'Completed'),
(1, 2, 2, 'Completed'),
(1, 3, 1, 'Completed'),
(2, 1, 4, 'Completed'),
(2, 3, 3, 'Completed'),
(3, 1, 1, 'Completed'),
(3, 2, 1, 'Completed'),
(3, 4, 1, 'Completed'),
(4, 1, 2, 'Completed'),
(4, 3, 3, 'Completed'),
(4, 4, 2, 'Completed'),
(5, 1, 1, 'Completed'),
(5, 2, 3, 'Completed'),
(5, 3, 2, 'Completed'),
(6, 1, 3, 'Completed'),
(6, 3, 3, 'Completed'),
(6, 4, 3, 'Completed'),
(7, 1, 1, 'Completed'),
(7, 5, 2, 'Completed'),
(8, 2, 4, 'Completed'),
(8, 5, 5, 'Completed');

INSERT INTO Organisations (id, name, address) VALUES
(1, 'Google India', 'RMZ Infinity, Benniganahalli, Bengaluru'),
(2, 'Citi Bank', 'Bagmane Constellation Business Park, Bengaluru'),
(3, 'Qualcomm India', 'Whitefield, Bengaluru'),
(4, 'Stripe', 'Embassy TechVillage, Bengaluru'),
(5, 'Atlassian', 'Divyasree Technopolis, Bengaluru');

INSERT INTO Placement (id, organisation, profile, description, intake, minimum_grade) VALUES
(1, 1, 'Software Engineer - AI/ML', 'Work on large-scale ML infrastructure and search ranking.', 5, 3.60),
(2, 2, 'Quantitative Risk Analyst', 'Model validation and credit risk analytics.', 4, 3.50),
(3, 3, 'Embedded Systems Engineer', 'Firmware and modem optimization for Snapdragon.', 6, 3.00),
(4, 4, 'Backend Engineering Intern', 'Open to all domains and specialisations with no grade cutoff.', 10, NULL),
(5, 5, 'Platform Engineer', 'High-availability backend services and distributed storage.', 2, 3.95);

-- Offer 1: Domain 1 + Spec 1 (eligible for Student 1, 3)
-- Offer 2: Domain 1 + any Spec (eligible for Student 1, 3, 4)
-- Offer 3: Domain 3 + Spec 2 (eligible for Student 2, 7)
-- Offer 4: No filter rows (open to all)
-- Offer 5: Domain 1 + Spec 1, min grade 3.95 (eligible for Student 3)
INSERT INTO Placement_Filter (placement_id, specialisation, domain) VALUES
(1, 1, 1),
(2, NULL, 1),
(3, 2, 3),
(5, 1, 1);
