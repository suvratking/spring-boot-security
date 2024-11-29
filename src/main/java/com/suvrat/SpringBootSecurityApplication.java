package com.suvrat;

import com.suvrat.auth.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@RequiredArgsConstructor
public class SpringBootSecurityApplication {

	private final RoleRepository roleRepository;

	public static void main(String[] args) {
		SpringApplication.run(SpringBootSecurityApplication.class, args);
	}

	@PostConstruct
	public void init(){
		/*Optional<RoleView> roleView = roleRepository.findByRoleCode("USER", RoleView.class);
		System.out.println(roleView);
		Optional<RoleViewOpen> roleViewOpen = roleRepository.findByRoleCode("USER", RoleViewOpen.class);
		System.out.println(roleViewOpen);*/

//		Stream<Role> roleStream = Stream.iterate(Role.builder().roleCode("A").id(1L).build(), role -> Role.builder().roleCode("ROLE_" + String.valueOf(System.currentTimeMillis()).substring(10)).id(role.getId() + 1).build()).limit(200);

//		roleStream.forEach(System.out::println);

//		Double collect = roleStream.collect(Collectors.averagingDouble(Role::getId));
//		System.out.println(collect);
//		System.out.println(roleStream.collect(Collectors.toCollection(HashSet::new)).toString());
//		Stream<Long> collect = roleStream.collect(Collectors.collectingAndThen(toList(), list -> list.stream().map(Role::getId)));
//		Map<Boolean, List<Long>> collect = roleStream.map(Role::getId).collect(Collectors.partitioningBy(role -> role % 3 == 0));
		/*Map<String, Object> collect = roleStream.collect(Collectors.teeing(
				Collectors.filtering(role -> role.getId() % 33 == 0, counting()),
				Collectors.filtering(role -> role.getId() % 33 == 0, Collectors.mapping(Role::getId, toList())),
				(count, list) -> Map.of("count", count, "list", list)
		));*/
		/*List<Role> collect = roleStream.<Role>mapMulti((role, consumer) -> {
			if (role.getId() % 2 == 0) {
				consumer.accept(Role.builder().id(role.getId()).roleCode("A").build());
			}else {
				consumer.accept(role);
			}
		}).toList();*/

	}

}
