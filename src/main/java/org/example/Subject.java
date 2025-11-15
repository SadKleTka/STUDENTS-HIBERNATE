package org.example;


import jakarta.persistence.*;
import org.hibernate.annotations.Cascade;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "subject")
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", referencedColumnName = "id")
    private Course subjectCourse;

    @OneToMany(mappedBy = "subject", orphanRemoval = true)
    @Cascade({org.hibernate.annotations.CascadeType.PERSIST,  org.hibernate.annotations.CascadeType.REMOVE})
    private Set<StudentSubject> studentSubjects = new HashSet<>();

    public Subject() {}

    public Subject(String name, Course subjectCourse) {
        this.name = name;
        this.subjectCourse = subjectCourse;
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

    public Course getSubjectCourse() {
        return subjectCourse;
    }

    public void setSubjectCourse(Course subjectCourse) {
        this.subjectCourse = subjectCourse;
    }

    public Set<StudentSubject> getStudentSubjects() {
        return studentSubjects;
    }

    public void setStudentSubjects(Set<StudentSubject> studentSubjects) {
        this.studentSubjects = studentSubjects;
    }

    @Override
    public String toString() {
        return name;
    }
}
