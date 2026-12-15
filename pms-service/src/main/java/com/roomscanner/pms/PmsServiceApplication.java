package com.roomscanner.pms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Shared Property Management System used by every squad (PQ-813). Skeleton only: the business
 * structure is added once the PMS design is agreed (PQ-804).
 */
@SpringBootApplication
public class PmsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PmsServiceApplication.class, args);
	}

}
