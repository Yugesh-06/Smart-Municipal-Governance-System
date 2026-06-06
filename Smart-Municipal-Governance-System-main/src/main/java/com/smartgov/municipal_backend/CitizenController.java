package com.smartgov.municipal_backend;

import java.util.Map;
import java.util.Optional; // <-- Ensure this is imported for Optional

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping; 
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController 
@RequestMapping("/api/citizen") 
public class CitizenController {

    // 1. Inject the Repository (The tool to save data)
    @Autowired
    private CitizenRepository citizenRepository;

    // --- EXISTING /register ENDPOINT ---
    @PostMapping("/register") 
    public Map<String, String> registerCitizen(@RequestBody Map<String, Object> registrationData) {

        // 2. Create and Populate the Citizen Entity
        Citizen citizen = new Citizen();
        citizen.setName((String) registrationData.get("name"));
        citizen.setEmail((String) registrationData.get("email"));
        citizen.setPassword((String) registrationData.get("password")); 

        // Handle the municipalityId being sent as a String from the form
        Object municipalityIdObj = registrationData.get("municipalityId");
        if (municipalityIdObj != null) {
            try {
                // Convert to Integer before setting
                citizen.setMunicipalityId(Integer.parseInt(municipalityIdObj.toString()));
            } catch (NumberFormatException e) {
                // Log error but proceed without ID if conversion fails
                System.err.println("Error converting municipalityId: " + e.getMessage());
            }
        }

        // 3. Save the Citizen to the MySQL database
        citizenRepository.save(citizen); 

        System.out.println("✅ Citizen SAVED to database: " + citizen.getEmail());

        return Map.of("message", "Citizen registered successfully! Ready for login.", "success", "true");
    }

    // --- UPDATED /login ENDPOINT (FIXES "WELCOME AHMED" BUG) ---
    @PostMapping("/login") 
    public Map<String, Object> loginCitizen(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");

        // 1. Find the user by email, which returns an Optional<Citizen>
        Optional<Citizen> userOptional = citizenRepository.findByEmail(email); 

        // 2. Check if the Optional contains a user and perform password check
        if (userOptional.isPresent()) {
            Citizen user = userOptional.get(); // Safely extract the Citizen object
            
            // Simple password check (Note: In production, passwords must be hashed!)
            if (user.getPassword().equals(password)) {
                
                // SUCCESS: Return the user's name to the front-end
                return Map.of(
                    "success", true,
                    "message", "Login successful",
                    "name", user.getName() // <--- This sends the actual name!
                );
            }
        }
        
        // FAILURE (either user not found OR password was incorrect)
        return Map.of(
            "success", false,
            "message", "Invalid email or password"
        );
    }


    // --- EXISTING /test ENDPOINT ---
    @GetMapping("/test") 
    public Map<String, String> testConnection() {
        // Return a simple JSON response to confirm the backend is alive and accessible
        return Map.of("message", "API connection test successful!", "status", "ok");
    }
}