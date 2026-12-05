/*
 * Contains the fundoo notes application code for Fundoo Notes.
 * It is used when the application runs.
 */
package com.bridgelabz.fundoonotes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
// Start the Fundoo Notes application.
public class FundooNotesApplication {
    public static void main(String[] args) {
        SpringApplication.run(FundooNotesApplication.class, args);

        System.out.println("BACKEND IS ON");

    }
}
