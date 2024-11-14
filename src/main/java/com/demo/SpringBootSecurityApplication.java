package com.demo;

import com.demo.auth.dto.RegisterRequest;
import com.demo.auth.service.AuthService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
@RequiredArgsConstructor
public class SpringBootSecurityApplication {
	private final AuthService service;

	public static void main(String[] args) {
		SpringApplication.run(SpringBootSecurityApplication.class, args);
	}

	@PostConstruct
	public void init(){
//		var req = RegisterRequest.builder().roles(List.of(152L)).mailId("suvrat777@gmail.com").name("Suvrat").password("password").build();
//		service.register(req);
	}

}
