package com.server.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.server.model.entities.Movie;
import com.server.model.entities.Person;
import com.server.model.entities.Role;
import com.server.model.entities.Screening;
import com.server.model.entities.Seat;
import com.server.model.entities.User;
import com.server.repositories.SeatDAO;
import com.server.security.PasswordHasher;
import com.server.security.Roles;
import com.server.services.MovieService;
import com.server.services.PersonService;
import com.server.services.RoleService;
import com.server.services.ScreeningService;
import com.server.services.UserService;

/**
 * Создаёт роли и (если задан ADMIN_PASSWORD) учётную запись администратора при первом запуске.
 */
public final class DataInitializer {
    private static final int HALL_ROWS = 8;
    private static final int SEATS_PER_ROW = 10;

    private DataInitializer() {}

    public static void run() {
        RoleService roleService = new RoleService();
        Role adminRole = ensureRole(roleService, Roles.ADMIN);
        ensureRole(roleService, Roles.USER);
        ensureSeats();
        if (!"false".equalsIgnoreCase(System.getenv("SEED_DEMO_DATA"))) {
            seedDemoMovies();
        }

        String adminPassword = System.getenv("ADMIN_PASSWORD");
        if (adminPassword == null || adminPassword.isBlank()) {
            return;
        }
        String adminUsername = System.getenv().getOrDefault("ADMIN_USERNAME", "admin");

        UserService userService = new UserService();
        if (userService.findByUsername(adminUsername) != null) {
            return;
        }

        Person person = new Person();
        person.setFirstName("Admin");
        person.setLastName("Admin");
        new PersonService().saveEntity(person);

        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPassword(PasswordHasher.hash(adminPassword));
        admin.setRole(adminRole);
        admin.setPerson(person);
        userService.saveEntity(admin);
        System.out.println("Создан администратор: " + adminUsername);
    }

    /** Зал 8 рядов по 10 мест, если места ещё не заведены. */
    private static void ensureSeats() {
        SeatDAO seatDAO = new SeatDAO();
        if (seatDAO.count() > 0) {
            return;
        }
        for (int row = 1; row <= HALL_ROWS; row++) {
            for (int number = 1; number <= SEATS_PER_ROW; number++) {
                Seat seat = new Seat();
                seat.setRowNum(row);
                seat.setSeatNum(number);
                seatDAO.save(seat);
            }
        }
    }

    /** Несколько фильмов и сеансов на ближайшие дни, чтобы приложение не было пустым. */
    private static void seedDemoMovies() {
        MovieService movieService = new MovieService();
        if (!movieService.findAllEntities().isEmpty()) {
            return;
        }
        Object[][] movies = {
                {"Интерстеллар", 169, 2014, "8.6"},
                {"Начало", 148, 2010, "8.7"},
                {"Дюна", 155, 2021, "7.9"},
                {"Остров проклятых", 138, 2010, "8.5"},
        };
        ScreeningService screeningService = new ScreeningService();
        LocalDate today = LocalDate.now();
        int[] hours = {12, 16, 20};
        for (int i = 0; i < movies.length; i++) {
            Movie movie = new Movie();
            movie.setTitle((String) movies[i][0]);
            movie.setDurationMinutes((Integer) movies[i][1]);
            movie.setReleaseYear((Integer) movies[i][2]);
            movie.setRating(new BigDecimal((String) movies[i][3]));
            movieService.create(movie);

            for (int day = 0; day < 3; day++) {
                Screening screening = new Screening();
                screening.setMovie(movie);
                screening.setStartTime(today.plusDays(day + 1).atTime(hours[(i + day) % hours.length], 0));
                screening.setBasePrice(new BigDecimal(day == 2 ? "12.00" : "9.50"));
                screeningService.create(screening);
            }
        }
        System.out.println("Добавлены демо-фильмы и сеансы");
    }

    private static Role ensureRole(RoleService roleService, String name) {
        Role role = roleService.findRoleByName(name);
        if (role == null) {
            role = new Role();
            role.setRole_name(name);
            roleService.saveEntity(role);
        }
        return role;
    }
}
