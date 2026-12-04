USE academic_erp;

-- OAuth user roles (replace with your student and admin email addresses)
INSERT INTO app_users (email, role) VALUES
('student.user@gmail.com', 'ROLE_STUDENT'),
('admin.user@gmail.com', 'ROLE_ADMIN');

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
(4, 'B', 3.00, 'Average');

INSERT INTO Courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
(1, 'CS511', 'Algorithms', 'Design and Analysis of Algorithms', 2026, 'Term 1', 'Dr. Rao', 4, 150),
(2, 'CS512', 'Machine Learning', 'Statistical Machine Learning', 2026, 'Term 1', 'Dr. Menon', 4, 120),
(3, 'CS513', 'Software Systems', 'Enterprise Software Development', 2026, 'Term 1', 'Dr. Nair', 4, 150);

-- Student 1 email must match the ROLE_STUDENT email in app_users
INSERT INTO Students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
(1, 'MT2026001', 'Karthik', 'Reddy', 'student.user@gmail.com', '/uploads/photos/MT2026001.jpg', 3.90, 12, 2028, 1, 1),
(2, 'MT2026002', 'Nikhil', 'Joshi', 'nikhil.joshi@example.com', '/uploads/photos/MT2026002.jpg', 3.20, 8, 2028, 3, 2);

INSERT INTO Student_Courses (student_id, course_id, grade_id, comments) VALUES
(1, 1, 1, 'Completed'),
(1, 2, 2, 'Completed'),
(1, 3, 1, 'Completed'),
(2, 1, 4, 'Completed'),
(2, 3, 3, 'Completed');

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

-- Offer 1: Domain 1 + Spec 1 (eligible for Student 1)
-- Offer 2: Domain 1 + any Spec (eligible for Student 1)
-- Offer 3: Domain 3 + Spec 2 (ineligible for Student 1 by domain/spec)
-- Offer 4: No filter rows (open to all)
-- Offer 5: Domain 1 + Spec 1, min grade 3.95 (ineligible for Student 1 by grade)
INSERT INTO Placement_Filter (placement_id, specialisation, domain) VALUES
(1, 1, 1),
(2, NULL, 1),
(3, 2, 3),
(5, 1, 1);
