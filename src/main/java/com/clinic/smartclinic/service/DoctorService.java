
package com.clinic.smartclinic.service;

import com.clinic.smartclinic.entity.Appointment;
import com.clinic.smartclinic.entity.Doctor;
import com.clinic.smartclinic.repository.AppointmentRepository;
import com.clinic.smartclinic.repository.DoctorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository,
            PasswordEncoder passwordEncoder) {

        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // Search doctors by speciality and available time
    public List<Doctor> searchDoctorsBySpecialityAndTime(
            String speciality, String time) {

        return doctorRepository.findBySpecialityIgnoreCase(speciality)
                .stream()
                .filter(doctor -> doctor.getAvailableTimes() != null
                        && doctor.getAvailableTimes().contains(time))
                .toList();
    }

    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

    public Optional<Doctor> getDoctorByEmail(String email) {
        return doctorRepository.findByEmail(email);
    }

    public Doctor saveDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public void deleteDoctor(Long id) {
        doctorRepository.deleteById(id);
    }

    // Retrieve available time slots for a doctor on a given date
    public List<String> getAvailableTimeSlots(Long doctorId, LocalDate date) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        List<String> availableSlots = doctor.getAvailableTimes();

        if (availableSlots == null || availableSlots.isEmpty()) {
            return List.of();
        }

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay().minusNanos(1);

        List<Appointment> bookedAppointments =
                appointmentRepository
                        .findByDoctorDoctorIdAndAppointmentTimeBetween(
                                doctorId, start, end);

        List<String> bookedSlots = bookedAppointments.stream()
                .map(appointment ->
                        appointment.getAppointmentTime().toLocalTime().toString())
                .toList();

        return availableSlots.stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .toList();
    }

    // Validate doctor login credentials
    public Map<String, Object> validateDoctorLogin(
            String email, String password) {

        Map<String, Object> response = new HashMap<>();

        Optional<Doctor> doctorOptional = doctorRepository.findByEmail(email);

        if (doctorOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }

        Doctor doctor = doctorOptional.get();

        if (!passwordEncoder.matches(password, doctor.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return response;
        }

        response.put("success", true);
        response.put("message", "Doctor login successful");
        response.put("doctorId", doctor.getDoctorId());
        response.put("email", doctor.getEmail());

        return response;
    }
}
