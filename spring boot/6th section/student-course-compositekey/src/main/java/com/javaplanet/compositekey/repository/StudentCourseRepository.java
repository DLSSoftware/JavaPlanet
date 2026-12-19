package com.javaplanet.compositekey.repository;

import com.javaplanet.compositekey.entity.StudentCourse;
import com.javaplanet.compositekey.entity.StudentCourseId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// the ID type is the composite key class
@Repository
public interface StudentCourseRepository extends JpaRepository<StudentCourse, StudentCourseId> {

    // navigates id.studentId
    List<StudentCourse> findByIdStudentId(Long studentId);

    // navigates id.courseId
    List<StudentCourse> findByIdCourseId(Long courseId);
}
