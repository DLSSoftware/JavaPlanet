package net.codejava.embedded_server.repository;

import net.codejava.embedded_server.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {}
