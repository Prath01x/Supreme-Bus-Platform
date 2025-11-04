package de.route404.busflotten;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BusflottenApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(BusflottenApplication.class, args);
    }
}