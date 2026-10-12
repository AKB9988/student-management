package com.example.ucs067.studentmanagement.repository;

import com.example.ucs067.studentmanagement.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {
}
