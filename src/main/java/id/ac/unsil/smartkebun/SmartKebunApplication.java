package id.ac.unsil.smartkebun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Menjalankan aplikasi akan membuat skema tabel dari entitas modul Perangkat IoT &amp; Jadwal. */
@SpringBootApplication
public class SmartKebunApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartKebunApplication.class, args);
    }
}
