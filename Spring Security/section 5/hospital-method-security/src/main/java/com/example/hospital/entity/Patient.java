package com.example.hospital.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer age;
    private String gender;
    private String ward;

    private String diagnosis;
    private String treatmentNotes;
    private String vitals;

    // username of the doctor responsible for this patient
    private String assignedDoctor;

    // ADMITTED or DISCHARGED
    private String status;

    public Patient() {
    }

    public Patient(String name, Integer age, String gender, String ward,
                   String diagnosis, String assignedDoctor) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.ward = ward;
        this.diagnosis = diagnosis;
        this.assignedDoctor = assignedDoctor;
        this.status = "ADMITTED";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatmentNotes() { return treatmentNotes; }
    public void setTreatmentNotes(String treatmentNotes) { this.treatmentNotes = treatmentNotes; }

    public String getVitals() { return vitals; }
    public void setVitals(String vitals) { this.vitals = vitals; }

    public String getAssignedDoctor() { return assignedDoctor; }
    public void setAssignedDoctor(String assignedDoctor) { this.assignedDoctor = assignedDoctor; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
