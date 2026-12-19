package com.example.departmentservice.service;

import com.example.departmentservice.entity.Department;
import com.example.departmentservice.repository.DepartmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit test: only DepartmentService is real, the repository is a Mockito mock (no Spring, no database). */
@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void createDepartment_savesNewDepartment() {
        when(departmentRepository.existsByName("Engineering")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> {
            Department department = invocation.getArgument(0);
            department.setId(1L);
            return department;
        });

        Department saved = departmentService.createDepartment(new Department("Engineering", "Hyderabad"));

        assertEquals(1L, saved.getId());
        assertEquals("Engineering", saved.getName());
        verify(departmentRepository).save(any(Department.class));
    }

    @Test
    void createDepartment_duplicateName_throwsConflict() {
        when(departmentRepository.existsByName("Engineering")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> departmentService.createDepartment(new Department("Engineering", "Hyderabad")));

        assertEquals(409, ex.getStatusCode().value());
        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void getDepartmentById_returnsDepartment() {
        Department department = new Department("HR", "Bengaluru");
        department.setId(2L);
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(department));

        Department found = departmentService.getDepartmentById(2L);

        assertEquals("HR", found.getName());
    }

    @Test
    void getDepartmentById_notFound_throws404() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> departmentService.getDepartmentById(99L));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void deleteDepartment_removesExistingDepartment() {
        Department department = new Department("HR", "Bengaluru");
        department.setId(2L);
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(department));

        departmentService.deleteDepartment(2L);

        verify(departmentRepository).delete(department);
    }
}
