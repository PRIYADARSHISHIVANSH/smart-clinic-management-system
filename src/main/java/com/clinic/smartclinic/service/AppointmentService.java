
package com.clinic.smartclinic.service;

import com.clinic.smartclinic.entity.Appointment;
import com.clinic.smartclinic.entity.Doctor;
import com.clinic.smartclinic.entity.Patient;
import com.clinic.smartclinic.repository.AppointmentRepository;
import com.clinic.smartclinic.repository.DoctorRepository;
import com.clinic.smartclinic.repository.PatientRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientPatientId(patientId);
    }

    public List<Appointment> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorDoctorId(doctorId);
    }

    public Appointment saveAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    public void deleteAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }

    // Book an appointment for the authenticated patient
    public Appointment bookAppointment(
            Long doctorId,
            LocalDateTime appointmentTime,
            String patientEmail) {

        if (appointmentTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment time is required");
        }

        if (!appointmentTime.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment must be scheduled in the future");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor not found"));

        Patient patient = patientRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient not found"));

        List<String> availableTimes = doctor.getAvailableTimes();

        String requestedTime =
                appointmentTime.toLocalTime().format(TIME_FORMAT);

        if (availableTimes == null ||
                !availableTimes.contains(requestedTime)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected time is not available for this doctor");
        }

        LocalDate date = appointmentTime.toLocalDate();

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<Appointment> dailyAppointments =
                appointmentRepository
                        .findByDoctorDoctorIdAndAppointmentTimeBetween(
                                doctorId,
                                startOfDay,
                                endOfDay);

        boolean slotBooked = dailyAppointments.stream()
                .anyMatch(existing ->
                        existing.getAppointmentTime().equals(appointmentTime)
                        && !"CANCELLED".equalsIgnoreCase(existing.getStatus()));

        if (slotBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This appointment slot is already booked");
        }

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setStatus("BOOKED");

        return appointmentRepository.save(appointment);
    }
}
