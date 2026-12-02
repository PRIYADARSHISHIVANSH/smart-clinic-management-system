
package com.clinic.smartclinic.service;

import com.clinic.smartclinic.entity.Admin;
import com.clinic.smartclinic.entity.Doctor;
import com.clinic.smartclinic.entity.Patient;
import com.clinic.smartclinic.repository.AdminRepository;
import com.clinic.smartclinic.repository.DoctorRepository;
import com.clinic.smartclinic.repository.PatientRepository;
import com.clinic.smartclinic.security.TokenService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

@Service
public class AuthService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Map<String, Object> patientLogin(String identifier, String password) {
        Optional<Patient> optional =
                patientRepository.findByEmailOrPhone(identifier, identifier);

        if (optional.isEmpty()) return failureResponse();

        Patient patient = optional.get();

        if (!passwordMatchesAndUpgrade(password, patient.getPassword(),
                encoded -> {
                    patient.setPassword(encoded);
                    patientRepository.save(patient);
                })) return failureResponse();

        return successResponse(
                patient.getEmail(), patient.getName(),
                "PATIENT", "patientId", patient.getPatientId());
    }

    public Map<String, Object> doctorLogin(String email, String password) {
        Optional<Doctor> optional = doctorRepository.findByEmail(email);

        if (optional.isEmpty()) return failureResponse();

        Doctor doctor = optional.get();

        if (!passwordMatchesAndUpgrade(password, doctor.getPassword(),
                encoded -> {
                    doctor.setPassword(encoded);
                    doctorRepository.save(doctor);
                })) return failureResponse();

        return successResponse(
                doctor.getEmail(), doctor.getName(),
                "DOCTOR", "doctorId", doctor.getDoctorId());
    }

    public Map<String, Object> adminLogin(String email, String password) {
        Optional<Admin> optional = adminRepository.findByEmail(email);

        if (optional.isEmpty()) return failureResponse();

        Admin admin = optional.get();

        if (!passwordMatchesAndUpgrade(password, admin.getPassword(),
                encoded -> {
                    admin.setPassword(encoded);
                    adminRepository.save(admin);
                })) return failureResponse();

        return successResponse(
                admin.getEmail(), admin.getName(),
                "ADMIN", "adminId", admin.getAdminId());
    }

    private boolean passwordMatchesAndUpgrade(
            String rawPassword,
            String storedPassword,
            Consumer<String> saveEncodedPassword) {

        if (passwordEncoder.matches(rawPassword, storedPassword)) {
            return true;
        }

        // Upgrade legacy plain-text demo passwords.
        if (rawPassword.equals(storedPassword)) {
            saveEncodedPassword.accept(passwordEncoder.encode(rawPassword));
            return true;
        }

        return false;
    }

    private Map<String, Object> successResponse(
            String email, String name, String role,
            String idKey, Long id) {

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", role + " login successful");
        response.put("role", role);
        response.put(idKey, id);
        response.put("name", name);
        response.put("email", email);
     response.put("token", tokenService.generateToken(email, role));

        return response;
    }

    private Map<String, Object> failureResponse() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid email or password");
        return response;
    }
}
