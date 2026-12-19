package com.example.listing.repository;

import com.example.listing.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Search (keyword + optional department) + Sorting + Pagination in ONE query.
    // The Pageable carries both the page details and the sort order.
    // An empty keyword/department means "no filter".
    @Query("SELECT s FROM Student s WHERE "
            + "(LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + " LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + " LOWER(s.department) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND "
            + "(:department = '' OR LOWER(s.department) = LOWER(:department))")
    Page<Student> searchStudents(@Param("keyword") String keyword,
                                 @Param("department") String department,
                                 Pageable pageable);
}
