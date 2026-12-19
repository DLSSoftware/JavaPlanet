package com.example.collegeconfig.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "college")
public class CollegeProperties {

    private String name;
    private String code;
    private String academicYear;      // college.academic-year
    private Department department = new Department();

    public static class Department {
        private String name;
        private String code;
        private String head;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getHead() { return head; }
        public void setHead(String head) { this.head = head; }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
