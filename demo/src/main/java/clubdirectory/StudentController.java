package clubdirectory;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    // STUDENT REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, String> data) {

        String name = data.get("name");
        String email = data.get("email");
        String password = data.get("password");

        if (name == null || email == null || password == null ||
            name.isBlank() || email.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "All fields are required"));
        }

        if (password.length() < 8) {
            return ResponseEntity.badRequest()
                .body(Map.of("message",
                    "Password must be at least 8 characters"));
        }

        String normalizedEmail = email.trim().toLowerCase();

        if (studentRepository.existsByEmail(normalizedEmail)) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Email already registered"));
        }

        Student student = new Student();
        student.setName(name.trim());
        student.setEmail(normalizedEmail);
        student.setPasswordHash(passwordEncoder.encode(password));

        studentRepository.save(student);

        return ResponseEntity.ok(
            Map.of("message", "Registration successful")
        );
    }

    // STUDENT LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> data,
            HttpSession session) {

        String email = data.get("email");
        String password = data.get("password");

        if (email == null || password == null ||
            email.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest()
                .body(Map.of("message",
                    "Email and password required"));
        }

        String normalizedEmail = email.trim().toLowerCase();

        try {
            Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        normalizedEmail, password
                    )
                );

            SecurityContext context =
                SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            session.setAttribute(
                HttpSessionSecurityContextRepository
                    .SPRING_SECURITY_CONTEXT_KEY,
                context
            );

            Student student = studentRepository
                .findByEmail(normalizedEmail)
                .orElseThrow();

            return ResponseEntity.ok(
                Map.of(
                    "message", "Login successful",
                    "studentId", student.getId(),
                    "name", student.getName(),
                    "email", student.getEmail()
                )
            );

        } catch (AuthenticationException error) {

            SecurityContextHolder.clearContext();

            return ResponseEntity.status(401)
                .body(Map.of(
                    "message", "Invalid email or password"
                ));
        }
    }

    // STUDENT LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(
            Map.of("message", "Logout successful")
        );
    }
}
