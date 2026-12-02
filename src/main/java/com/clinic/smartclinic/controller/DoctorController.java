
package com.clinic.smartclinic.controller;

import com.clinic.smartclinic.entity.Doctor;
import com.clinic.smartclinic.service.DoctorService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // Safe response: never expose password or password hash
    public record DoctorResponse(
            Long doctorId,
            String name,
            String email,
            String phone,
            String speciality,
            List<String> availableTimes) {
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getDoctorId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getPhone(),
                doctor.getSpeciality(),
                doctor.getAvailableTimes()
        );
    }

    @GetMapping
    public List<DoctorResponse> getAllDoctors() {
        return doctorService.getAllDoctors()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Search doctors by speciality and available time
    @GetMapping("/search")
    public List<DoctorResponse> searchDoctors(
            @RequestParam String speciality,
            @RequestParam String time) {

        return doctorService
                .searchDoctorsBySpecialityAndTime(speciality, time)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctorById(
            @PathVariable Long id) {

        return doctorService.getDoctorById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Check available appointment slots for a particular date
    @GetMapping("/{id}/availability")
    public List<String> getAvailableSlots(
            @PathVariable Long id,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return doctorService.getAvailableTimeSlots(id, date);
    }

    @PostMapping
    public DoctorResponse createDoctor(@RequestBody Doctor doctor) {
        Doctor savedDoctor = doctorService.saveDoctor(doctor);
        return toResponse(savedDoctor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
}
