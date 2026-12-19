package com.example.search.repository;

import com.example.search.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Partial match, ignoring upper/lower case (name LIKE %value%)
    List<Student> findByNameContainingIgnoreCase(String name);

    List<Student> findByEmailContainingIgnoreCase(String email);

    // Exact match, ignoring upper/lower case
    List<Student> findByDepartmentIgnoreCase(String department);

    // One keyword searched across name OR email OR department
    @Query("SELECT s FROM Student s WHERE "
            + "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(s.department) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Student> searchByKeyword(@Param("keyword") String keyword);

    // Combined filter: every value that is supplied must match (empty value = ignored)
    @Query("SELECT s FROM Student s WHERE "
            + "LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')) AND "
            + "LOWER(s.email) LIKE LOWER(CONCAT('%', :email, '%')) AND "
            + "(:department = '' OR LOWER(s.department) = LOWER(:department))")
    List<Student> searchByFilters(@Param("name") String name,
                                  @Param("email") String email,
                                  @Param("department") String department);
}
