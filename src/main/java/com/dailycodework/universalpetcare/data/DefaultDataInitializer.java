package com.dailycodework.universalpetcare.data;

import com.dailycodework.universalpetcare.model.Admin;
import com.dailycodework.universalpetcare.model.Patient;
import com.dailycodework.universalpetcare.model.Role;
import com.dailycodework.universalpetcare.model.Veterinarian;
import com.dailycodework.universalpetcare.repository.*;
import com.dailycodework.universalpetcare.service.role.IRoleService;
import com.dailycodework.universalpetcare.service.role.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Transactional
@RequiredArgsConstructor
public class DefaultDataInitializer implements ApplicationListener<ApplicationReadyEvent> {
    private final UserRepository userRepository;
    private final VeterinarianRepository veterinarianRepository;
   private final PatientRepository patientRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminRepository adminRepository;
    private final RoleService roleService;


    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
          Set<String> defaultRoles =  Set.of("ROLE_ADMIN", "ROLE_PATIENT", "ROLE_VET");
        createDefaultRoleIfNotExits(defaultRoles);

        createDefaultAdminIfNotExists();
       createDefaultVetIfNotExits();
       createDefaultPatientIfNotExits();
    }

    private void createDefaultVetIfNotExits() {
        Role vetRole = roleService.getRoleByName("ROLE_VET");

        // List of specializations to cycle through
        List<String> specializations = List.of(
                "Dermatologist",
                "Dentist",
                "Cardiologist",
                "Surgeon",
                "Ophthalmologist",
                "Pathologist",
                "Immunologist",
                "Nutritionist",
                "Pharmacologist",
                "General Practitioner"
        );

        for (int i = 1; i <= 10; i++) {
            String defaultEmail = "vet" + i + "@gmail.com";

            // Skip creating the vet if the email already exists
            if (userRepository.existsByEmail(defaultEmail)) {
                continue;
            }

            Veterinarian vet = new Veterinarian();
            vet.setFirstName("Vet");
            vet.setLastName("Number" + i);
            vet.setGender("Not Specified");
            vet.setPhoneNumber("1234567890");
            vet.setEmail(defaultEmail);
            vet.setPassword(passwordEncoder.encode("password" + i));
            vet.setUserType("VET");
            vet.setRoles(new HashSet<>(Collections.singletonList(vetRole)));

            // Assign specialization based on the current index
            String specialization = specializations.get((i - 1) % specializations.size());
            vet.setSpecialization(specialization);

            Veterinarian theVet = veterinarianRepository.save(vet);
            theVet.setEnabled(true);
            System.out.println("Default vet user " + i + " created successfully with specialization: " + specialization);
        }
    }



    private void createDefaultPatientIfNotExits(){
        Role patientRole =  roleService.getRoleByName("ROLE_PATIENT");
        for (int i = 1; i<=10; i++){
            String defaultEmail = "pat"+i+"@gmail.com";
            if (userRepository.existsByEmail(defaultEmail)){
                continue;
            }
            Patient pat = new Patient();
            pat.setFirstName("Pat");
            pat.setLastName("Patient" + i);
            pat.setGender("Not Specified");
            pat.setPhoneNumber("1234567890");
            pat.setEmail(defaultEmail);
            pat.setPassword(passwordEncoder.encode("password"+i));
            pat.setUserType("PATIENT");
            pat.setRoles(new HashSet<>(Collections.singletonList(patientRole)));
            Patient thePatient = patientRepository.save(pat);
            thePatient.setEnabled(true);
            System.out.println("Default vet user " + i + " created successfully.");
        }
    }


    private void createDefaultAdminIfNotExists() {
        Role adminRole = roleService.getRoleByName("ROLE_ADMIN");
        final String defaultAdminEmail = "olmypus.011@gmail.com";
        if (userRepository.findByEmail(defaultAdminEmail).isPresent()) {
            return;
        }

        Admin admin = new Admin();
        admin.setFirstName("DHAWAJ");
        admin.setLastName("GUPTA");
        admin.setGender("Male");
        admin.setPhoneNumber("6391876329");
        admin.setEmail(defaultAdminEmail);
        admin.setPassword(passwordEncoder.encode("dhawaj"));
        admin.setUserType("ADMIN");
        admin.setRoles(new HashSet<>(Collections.singletonList(adminRole)));
        Admin theAdmin = adminRepository.save(admin);
        theAdmin.setEnabled(true);
        System.out.println("Default admin user created successfully.");
    }


    private void createDefaultRoleIfNotExits(Set<String> roles){
        roles.stream()
                .filter(role -> roleRepository.findByName(role).isEmpty())
                .map(Role :: new).forEach(roleRepository::save);

    }
}
