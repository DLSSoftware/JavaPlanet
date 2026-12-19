package com.example.customvalidation.entity;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Custom validation annotation. Put it on the Student class to check admission eligibility.
// The validator logic is nested inside, so the whole custom rule lives in this one file.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AdmissionEligible.EligibilityValidator.class)
public @interface AdmissionEligible {

    // These three members are required by Bean Validation for every custom annotation
    String message() default "Student is not eligible for admission";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    // The actual rule
    class EligibilityValidator implements ConstraintValidator<AdmissionEligible, Student> {

        @Override
        public boolean isValid(Student student, ConstraintValidatorContext context) {
            // Missing values are reported by @NotNull / @NotBlank, so skip them here
            if (student.getAge() == null || student.getMarks() == null || student.getCourse() == null) {
                return true;
            }

            context.disableDefaultConstraintViolation();
            boolean valid = true;

            // Rule 1: age must be 17 to 25
            if (student.getAge() < 17 || student.getAge() > 25) {
                addError(context, "age", "Age must be between 17 and 25 for admission");
                valid = false;
            }

            // Rule 2: marks must reach the cutoff of the chosen course
            Integer cutoff = switch (student.getCourse()) {
                case "Engineering" -> 70;
                case "Science" -> 65;
                case "Commerce" -> 55;
                case "Arts" -> 50;
                default -> null;
            };

            if (cutoff == null) {
                addError(context, "course", "Course must be one of: Engineering, Science, Commerce, Arts");
                valid = false;
            } else if (student.getMarks() < cutoff) {
                addError(context, "marks", "Marks " + student.getMarks()
                        + " are below the cutoff of " + cutoff + " for " + student.getCourse());
                valid = false;
            }
            return valid;
        }

        // Attaches the message to a specific field, so the client sees field-level errors
        private void addError(ConstraintValidatorContext context, String field, String message) {
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }
    }
}
