package id.ac.unsil.smartkebun.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class AppConfig {

    /** Clock di-inject agar logika waktu (BR-02, BR-08/09, BR-11) mudah diuji. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
