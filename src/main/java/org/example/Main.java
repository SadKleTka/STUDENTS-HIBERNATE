package org.example;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.*;



class StudentDao {
    Course findCourse(Integer num) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Course course = null;
            if (num != null) {
                course = session.find(Course.class, num);
            }
            if (course == null) {
                return null;
            }

            tx.commit();
            return course;
        }
    }
    boolean addStudent(String name, String secondName, int age, Course course, int num) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            Student student = new Student(name, secondName, age, course);
            course = session.find(Course.class, num);
            course.addStudent(student);
            for (Subject subject : course.getSubjects()) {
                StudentSubject ss = new StudentSubject(student, subject, 0);
                student.getStudentSubjects().add(ss);
                subject.getStudentSubjects().add(ss);
            }
            session.persist(student);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        }
        finally {
            if (session != null) {
                session.close();
            }
        }
    }

    boolean removeStudent(String name, String secondName) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Student student = session.createQuery("FROM Student s WHERE s.name = :name AND s.secondName = :secondName", Student.class)
                    .setParameter("name", name)
                    .setParameter("secondName", secondName)
                    .uniqueResult();
            if (student == null) {
                return false;
            }
            Course course = student.getStudentCourse();
            course.removeStudent(student);
            session.remove(student);

            tx.commit();
        }
        catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
        return true;
    }

    Student findStudent(String name, String secondName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Student student = session.createQuery(
                            "SELECT DISTINCT s FROM Student s " +
                                    "LEFT JOIN FETCH s.studentCourse c " +
                                    "LEFT JOIN FETCH c.subjects " +
                                    "LEFT JOIN FETCH s.studentSubjects ss " +
                                    "LEFT JOIN FETCH ss.subject " +
                                    "WHERE s.name = :name AND s.secondName = :secondName", Student.class)
                    .setParameter("name", name)
                    .setParameter("secondName", secondName)
                    .uniqueResult();

            tx.commit();
            return student;
        }
    }


    boolean editScore(String name, String secondName, Map<String, Integer> scores) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Student student = findStudent(name, secondName);
            Set<StudentSubject> studentSubjects = student.getStudentSubjects();
            for (StudentSubject studentSubject : studentSubjects) {
                int score = scores.get(studentSubject.getSubject().getName());
                studentSubject.setGrade(score);
                session.merge(studentSubject);
            }

            tx.commit();
            return true;
        }
        catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }
}

class StudentService {
    void addStudent(StudentDao dao, Scanner scan) {
            System.out.print("Insert student name: ");
            String name = scan.nextLine();
            System.out.print("Insert student second name: ");
            String secondName = scan.nextLine();
            System.out.print("Insert student age: ");
            int age = scan.nextInt();
            scan.nextLine();
            System.out.print("Enter his course from these four (type a number): " +
                    "\n1) IT" +
                    "\n2) Business" +
                    "\n3) Medical" +
                    "\n4) Applied Mathematics" + "\n");
            Integer courseName = scan.nextInt();
            scan.nextLine();
            switch (courseName) {
                case 1 -> courseName = 1;
                case 2 -> courseName = 2;
                case 3 -> courseName = 3;
                case 4 -> courseName = 4;
                default -> courseName = null;
            }
            Course course;
            if (courseName == null) {
                System.out.println("Course not found");
                return;
            }
            else
                course = dao.findCourse(courseName);
            if (dao.addStudent(name, secondName, age, course, courseName))
                System.out.println("Student successfully added");
            else
                System.out.println("Student failed to add");
    }

    void removeStudent(StudentDao dao, Scanner scan) {
            System.out.print("Insert student name: ");
            String name = scan.nextLine();
            System.out.print("Insert student second name: ");
            String secondName = scan.nextLine();
            if (dao.removeStudent(name, secondName))
                System.out.println("Student successfully removed");
            else
                System.out.println("Student failed to removed");
    }

    void editScore(StudentDao dao, Scanner scan) {
        System.out.print("Insert student name: ");
        String name = scan.nextLine();
        System.out.print("Insert student second name: ");
        String secondName = scan.nextLine();
        Map<String, Integer> scores = new HashMap<>();
        Student student = dao.findStudent(name, secondName);
        if (student == null) {
            System.out.println("Student not found");
        }
        else {
            Course course = student.getStudentCourse();
            for (Subject subject : course.getSubjects()) {
                System.out.print("Enter score for " + subject.getName() + ": ");
                int score = scan.nextInt();
                scan.nextLine();
                scores.put(subject.getName(), score);
            }
            if (dao.editScore(name, secondName, scores))
                System.out.println("Student successfully edited");
            else
                System.out.println("Student failed to edited");
        }
    }

    void findStudent(StudentDao dao, Scanner scan) {
            System.out.println("Enter \"back\" to return to main menu");
            System.out.println();
            while (true) {
                System.out.print("Insert student name: ");
                String name = scan.nextLine();
                if (name.equalsIgnoreCase("back"))
                    break;
                System.out.print("Insert student second name: ");
                String secondName = scan.nextLine();
                if (secondName.equalsIgnoreCase("back"))
                    break;

                Student student = dao.findStudent(name, secondName);
                if (student == null)
                    System.out.println("Student not found");
                else {
                    System.out.println("Student successfully found");
                    System.out.println(student);
                }
            }
    }

    void listOfStudent(Scanner scan) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();

            List<Course> courses = session.createQuery("from Course", Course.class).list();

            for (Course course : courses) {
                System.out.println("Course: " + course.getName());
                Set<Student> students = course.getStudents();
                if (students.isEmpty()) {
                    System.out.println("  No students yet");
                } else {
                    for (Student student : students) {
                        System.out.println("  " + student.getName() + " " + student.getSecondName() + ", Age: " + student.getAge());
                    }
                }
            }

            session.getTransaction().commit();
        }
        System.out.println("\nIf you want to back in main menu press \"ENTER\"");
        scan.nextLine();
    }
}


class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        StudentDao dao = new StudentDao();
        StudentService seo = new StudentService();
                while (true) {
                    System.out.println("==============================\n" +
                            "\uD83D\uDCCB STUDENT MANAGEMENT SYSTEM\n" +
                            "==============================");
                    System.out.println("[1] Add student➕");
                    System.out.println("[2] Find student 🔍");
                    System.out.println("[3] List of all students 📋");
                    System.out.println("[4] Remove student ❌");
                    System.out.println("[5] Edit score ✏\uFE0F");
                    System.out.println("[0] Exit \uD83D\uDED1");
                    System.out.println("==============================");
                    String mainMenu = scan.nextLine();
                    switch (mainMenu) {
                        case "1" -> seo.addStudent(dao, scan);
                        case "2" -> seo.findStudent(dao, scan);
                        case "3" -> seo.listOfStudent(scan);
                        case "4" -> seo.removeStudent(dao, scan);
                        case "5" -> seo.editScore(dao, scan);
                        case "0" -> System.exit(0);
                        default -> System.out.println("Invalid input");
                    }
                }
    }
}