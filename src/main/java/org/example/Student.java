package org.example;


import jakarta.persistence.*;
import org.hibernate.annotations.Cascade;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "second_name")
    private String secondName;

    @Column(name = "age")
    private int age;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", referencedColumnName = "id")
    private Course studentCourse;

    @OneToMany(mappedBy = "student", orphanRemoval = true)
    @Cascade({org.hibernate.annotations.CascadeType.PERSIST,  org.hibernate.annotations.CascadeType.REMOVE})
    private Set<StudentSubject> studentSubjects = new HashSet<>();

    public Student() {}

    public Student(String name, String secondName, int age, Course studentCourse) {
        this.name = name;
        this.secondName = secondName;
        this.age = age;
        this.studentCourse = studentCourse;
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

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Course getStudentCourse() {
        return studentCourse;
    }

    public void setStudentCourse(Course studentCourse) {
        this.studentCourse = studentCourse;
    }

    public Set<StudentSubject> getStudentSubjects() {
        return studentSubjects;
    }

    public void setStudentSubjects(Set<StudentSubject> studentSubjects) {
        this.studentSubjects = studentSubjects;
    }

    @Override
    public String toString() {
        StringBuilder subjectsStr = new StringBuilder();
        for (StudentSubject ss : studentSubjects) {
            subjectsStr.append(ss.getSubject().getName())
                    .append(" (").append(ss.getGrade()).append(")")
                    .append("\n");
        }

        return "Course: " + (studentCourse != null ? studentCourse.getName() : "None") + "\n" +
                name + " " + secondName + ", Age: " + age + "\n" +
                "Subjects:\n" + subjectsStr;
    }

}
