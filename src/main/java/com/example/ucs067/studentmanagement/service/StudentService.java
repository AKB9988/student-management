package com.example.ucs067.studentmanagement.service;

import com.example.ucs067.studentmanagement.Student;
import com.example.ucs067.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        return studentRepository.save(student);
    }

    public Student getStudentById(int id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    public List<Student> getStudents() {
        return studentRepository.findAll();
    }

    public Student updateStudent(int id, Student student) {
        Student st = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        st.setName(student.getName());
        st.setEmail(student.getEmail());
        return studentRepository.save(st);
    }

    public void deleteStudent(int id) {
        if (!studentRepository.existsById(id))
            throw new RuntimeException("Student not found");
        studentRepository.deleteById(id);
    }
}
