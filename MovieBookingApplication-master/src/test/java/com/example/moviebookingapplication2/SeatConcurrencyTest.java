package com.example.moviebookingapplication2;

import com.example.moviebookingapplication2.Entity.*;
import com.example.moviebookingapplication2.dto.*;
import com.example.moviebookingapplication2.repository.*;
import com.example.moviebookingapplication2.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "jwt.secret=test-only-secret-key-not-for-production-1234567890",
        "spring.datasource.url=jdbc:mysql://localhost:3306/MOVIEBOOKINGAPP",
        "spring.datasource.username=root"
})
class SeatConcurrencyTest {

    @Autowired movieservice movieservice;
    @Autowired TheaterService theaterService;
    @Autowired showservice showservice;
    @Autowired bookingservice bookingservice;
    @Autowired userrepository userrepository;
    @Autowired bookingrepository bookingrepository;
    @Autowired showseatrepository showseatrepository;
    @Autowired showrepository showrepository;
    @Autowired theaterrepository theaterrepository;
    @Autowired movierepository movierepository;

    @Test
    void onlyOneUserCanBookTheSameSeat() throws Exception {
        user user = new user();
        user.setUsername("ct_" + System.currentTimeMillis());
        user.setPassword("not-used");
        user.setRoles(new HashSet<>(Set.of("ROLE_USER")));
        user = userrepository.save(user);

        moviedto m = new moviedto();
        m.setName("Concurrency Test");
        m.setGenre("Test");
        m.setLanguage("Test");
        m.setDuration(100);
        m.setReleaseDate(LocalDate.now());
        movie movie = movieservice.addMovie(m);

        Theaterdto t = new Theaterdto();
        t.setTheaterName("Test Hall");
        t.setTheaterLocation("Test");
        t.setTheaterCapacity(20);
        t.setTheaterScreenType("2D");
        theater theater = theaterService.addTheater(t);

        showdto s = new showdto();
        s.setMovieId(movie.getId());
        s.setTheaterId(theater.getId());
        s.setShowTime(LocalDateTime.now().plusDays(1));
        s.setPrice(200.0);
        show show = showservice.createshow(s);

        bookingdto request = new bookingdto();
        request.setShowId(show.getId());
        request.setNumberOfSeats(1);
        request.setSeatNumbers(List.of("A1"));

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        String username = user.getUsername();
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        bookingservice.createbooking(request, username);
                        return true;
                    } catch (ResponseStatusException e) {
                        assertEquals(409, e.getStatusCode().value());
                        return false;
                    }
                }));
            }
            start.countDown();

            int success = 0;
            for (Future<Boolean> result : results) {
                if (result.get(30, TimeUnit.SECONDS)) success++;
            }
            assertEquals(1, success);
            assertEquals(1, bookingrepository.findByShowId(show.getId()).size());
        } finally {
            pool.shutdownNow();
            showseatrepository.deleteAll(showseatrepository.findByShowId(show.getId()));
            bookingrepository.deleteAll(bookingrepository.findByShowId(show.getId()));
            showrepository.deleteById(show.getId());
            theaterrepository.deleteById(theater.getId());
            movierepository.deleteById(movie.getId());
            userrepository.deleteById(user.getId());
        }
    }
}
