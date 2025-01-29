package com.mct.dms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MapleDocStreamApplication {

	public static void main(String[] args) {
		SpringApplication.run(MapleDocStreamApplication.class, args);
	}

}

