
package com.clinic.smartclinic.controller;

import com.clinic.smartclinic.entity.Appointment;
import com.clinic.smartclinic.entity.Patient;
import com.clinic.smartclinic.repository.PatientRepository;
import com.clinic.smartclinic.service.AppointmentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientRepository patientRepository;

    public AppointmentController(
            AppointmentService appointmentService,
            PatientRepository patientRepository) {

        this.appointmentService = appointmentService;
        this.patientRepository = patientRepository;
    }

    // Response format that does not expose patient or doctor passwords
    public record AppointmentResponse(
            Long appointmentId,
            Long doctorId,
            String doctorName,
            Long patientId,
            String patientName,
            LocalDateTime appointmentTime,
            String status) {
    }

    // Request body for booking an appointment
    public record BookingRequest(
            Long doctorId,
            LocalDateTime appointmentTime) {
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getAppointmentId(),
                appointment.getDoctor().getDoctorId(),
                appointment.getDoctor().getName(),
                appointment.getPatient().getPatientId(),
                appointment.getPatient().getName(),
                appointment.getAppointmentTime(),
                appointment.getStatus()
        );
    }

    @GetMapping
    public List<AppointmentResponse> getAllAppointments() {
        return appointmentService.getAllAppointments()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(
            @PathVariable Long id) {

        return appointmentService.getAppointmentById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // A patient can view only their own appointments
    @GetMapping("/patient/{patientId}")
    public List<AppointmentResponse> getPatientAppointments(
            @PathVariable Long patientId,
            @AuthenticationPrincipal String patientEmail) {

        Patient patient = patientRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found"));

        if (!patient.getPatientId().equals(patientId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own appointments");
        }

        return appointmentService.getPatientAppointments(patientId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/doctor/{doctorId}")
    public List<AppointmentResponse> getDoctorAppointments(
            @PathVariable Long doctorId) {

        return appointmentService.getDoctorAppointments(doctorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Book an appointment for the logged-in patient
    @PostMapping
    public ResponseEntity<AppointmentResponse> createAppointment(
            @RequestBody BookingRequest request,
            @AuthenticationPrincipal String patientEmail) {

        if (request.doctorId() == null ||
                request.appointmentTime() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor ID and appointment time are required");
        }

        Appointment appointment = appointmentService.bookAppointment(
                request.doctorId(),
                request.appointmentTime(),
                patientEmail
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(appointment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(
            @PathVariable Long id) {

        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }
}
