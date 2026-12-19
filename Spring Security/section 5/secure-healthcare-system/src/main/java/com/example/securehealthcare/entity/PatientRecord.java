package com.example.securehealthcare.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "patient_records")
public class PatientRecord {

    // READ_ONLY: a client can never set these two fields (prevents mass assignment)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "ownerUsername is required")
    @Column(nullable = false)
    private String ownerUsername;

    @NotBlank(message = "patientName is required")
    @Size(max = 100, message = "patientName must be at most 100 characters")
    @Pattern(regexp = "^[A-Za-z .'-]*$", message = "patientName may contain only letters, space, dot, apostrophe and hyphen")
    @Column(nullable = false)
    private String patientName;

    @NotBlank(message = "diagnosis is required")
    @Size(max = 200, message = "diagnosis must be at most 200 characters")
    @Pattern(regexp = "^[^<>]*$", message = "HTML characters < and > are not allowed")
    @Column(nullable = false)
    private String diagnosis;

    @Size(max = 1000, message = "notes must be at most 1000 characters")
    @Pattern(regexp = "^[^<>]*$", message = "HTML characters < and > are not allowed")
    @Column(length = 1000)
    private String notes;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(nullable = false)
    private String createdBy;

    public PatientRecord() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
