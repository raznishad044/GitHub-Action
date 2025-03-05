package com.mct.dms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class  MapleDocStreamApplication {

	public static void main(String[] args) {
		SpringApplication.run(MapleDocStreamApplication.class, args);
	}

}

