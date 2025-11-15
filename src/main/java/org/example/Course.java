package org.example;


import jakarta.persistence.*;
import org.hibernate.annotations.Cascade;

import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "course")
public class Course {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @OneToMany(mappedBy = "studentCourse", orphanRemoval = true)
    @Cascade({org.hibernate.annotations.CascadeType.PERSIST,  org.hibernate.annotations.CascadeType.REMOVE})
    private Set<Student> students = new HashSet<>();

    @OneToMany(mappedBy = "subjectCourse", orphanRemoval = true)
    @Cascade({org.hibernate.annotations.CascadeType.PERSIST,  org.hibernate.annotations.CascadeType.REMOVE})
    private Set<Subject> subjects = new HashSet<>();

    public Course() {}

    public Course(String name) {
        this.name = name;
    }

    public void addStudent(Student student) {
        students.add(student);
        student.setStudentCourse(this);
    }

    public void removeStudent(Student student) {
        students.remove(student);
        student.setStudentCourse(null);
    }

    public void addSubject(Subject subject) {
        subjects.add(subject);
        subject.setSubjectCourse(this);
    }

    public void removeSubject(Subject subject) {
        subjects.remove(subject);
        subject.setSubjectCourse(null);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Student> getStudents() {
        return students;
    }

    public void setStudents(Set<Student> students) {
        this.students = students;
    }

    public Set<Subject> getSubjects() {
        return subjects;
    }

    public void setSubjects(Set<Subject> subjects) {
        this.subjects = subjects;
    }

    @Override
    public String toString() {
        return name;
    }
}
