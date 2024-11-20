package com.suvrat;

import com.suvrat.auth.repository.RoleRepository;
import com.suvrat.auth.view.RoleView;
import com.suvrat.auth.view.RoleViewOpen;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Optional;

@SpringBootApplication
@RequiredArgsConstructor
public class SpringBootSecurityApplication {

	private final RoleRepository roleRepository;

	public static void main(String[] args) {
		SpringApplication.run(SpringBootSecurityApplication.class, args);
	}

	@PostConstruct
	public void init(){
		Optional<RoleView> roleView = roleRepository.findByRoleCode("USER", RoleView.class);
		System.out.println(roleView);
		Optional<RoleViewOpen> roleViewOpen = roleRepository.findByRoleCode("USER", RoleViewOpen.class);
		System.out.println(roleViewOpen);
	}

}
