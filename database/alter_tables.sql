USE academic_erp;

-- Foreign Keys for Students
ALTER TABLE Students
    ADD CONSTRAINT fk_students_domain FOREIGN KEY (domain) REFERENCES Domains(domain_id),
    ADD CONSTRAINT fk_students_specialisation FOREIGN KEY (specialisation) REFERENCES Specialisation(specialisation_id),
    ADD CONSTRAINT fk_students_placement FOREIGN KEY (placement_id) REFERENCES Placement(id);

-- Foreign Keys for Student_Courses
ALTER TABLE Student_Courses
    ADD CONSTRAINT fk_sc_student FOREIGN KEY (student_id) REFERENCES Students(student_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_sc_course FOREIGN KEY (course_id) REFERENCES Courses(course_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_sc_grade FOREIGN KEY (grade_id) REFERENCES Grades(grade_id);

-- Foreign Keys for Placement
ALTER TABLE Placement
    ADD CONSTRAINT fk_placement_organisation FOREIGN KEY (organisation) REFERENCES Organisations(id) ON DELETE CASCADE;

-- Foreign Keys for Placement_Filter
ALTER TABLE Placement_Filter
    ADD CONSTRAINT fk_pf_placement FOREIGN KEY (placement_id) REFERENCES Placement(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_pf_specialisation FOREIGN KEY (specialisation) REFERENCES Specialisation(specialisation_id),
    ADD CONSTRAINT fk_pf_domain FOREIGN KEY (domain) REFERENCES Domains(domain_id);

-- Foreign Keys for Placement_Student
ALTER TABLE Placement_Student
    ADD CONSTRAINT fk_ps_placement FOREIGN KEY (placement_id) REFERENCES Placement(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_ps_student FOREIGN KEY (student_id) REFERENCES Students(student_id) ON DELETE CASCADE;