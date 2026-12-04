package com.uqu.eventportal.config;

import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.repository.UserRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Creates two demo accounts the first time the app runs, so everyone can log in from day 1.
 *   coordinator@uqu.edu.sa / Password123
 *   student@uqu.edu.sa     / Password123
 * Also adds demo workshops (published) so the catalog, booking and scanner can be tested.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final WorkshopRepository workshops;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, WorkshopRepository workshops, PasswordEncoder encoder) {
        this.users = users;
        this.workshops = workshops;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmail("coordinator@uqu.edu.sa")) {
            users.save(new User("Dr. Sarah", "coordinator@uqu.edu.sa", encoder.encode("Password123"), Role.COORDINATOR));
        }
        if (!users.existsByEmail("student@uqu.edu.sa")) {
            users.save(new User("Durar Al-Hasani", "student@uqu.edu.sa", encoder.encode("Password123"), Role.STUDENT));
        }

        // demo workshops: only added when the workshops table is empty
        if (workshops.count() == 0) {
            User coordinator = users.findByEmail("coordinator@uqu.edu.sa").get();
            LocalDateTime base = LocalDateTime.now().plusDays(7).withHour(10).withMinute(0).withSecond(0).withNano(0);

            addWorkshop(coordinator, "UI/UX Design Basics", "Learn the basics of user interface and user experience design.",
                    "Design", "Building 12, Hall A", base, 30);
            addWorkshop(coordinator, "Python for Data Science", "Hands-on introduction to Python for data analysis.",
                    "Computer Science", "Lab 3, Building 8", base.plusDays(2), 30);
            addWorkshop(coordinator, "Research Writing Skills", "How to write and structure an academic paper.",
                    "Research", "Library Hall", base.plusDays(4), 2);
            addWorkshop(coordinator, "AI & ML in Healthcare Research", "How machine learning is used in healthcare research.",
                    "Computer Science", "Innovation Hall C", base.plusDays(6), 30);
        }
    }

    // creates one PUBLISHED workshop that lasts 2 hours
    private void addWorkshop(User coordinator, String title, String description, String department,
                             String location, LocalDateTime start, int capacity) {
        Workshop w = new Workshop();
        w.setCoordinator(coordinator);
        w.setTitle(title);
        w.setDescription(description);
        w.setDepartment(department);
        w.setLocation(location);
        w.setStartTime(start);
        w.setEndTime(start.plusHours(2));
        w.setMaxCapacity(capacity);
        w.setStatus(WorkshopStatus.PUBLISHED);
        workshops.save(w);
    }
}