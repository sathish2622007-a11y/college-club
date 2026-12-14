package clubdirectory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class StudentDetailsService implements UserDetailsService {

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Student student = studentRepository
                .findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                    new UsernameNotFoundException("Student not found"));

        return User.withUsername(student.getEmail())
                .password(student.getPasswordHash())
                .roles("STUDENT")
                .build();
    }
}
