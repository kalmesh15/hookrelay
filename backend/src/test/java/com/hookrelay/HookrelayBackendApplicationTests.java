package com.hookrelay.hookrelay_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HookrelayBackendApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void shouldVerifyCiFailureDetection() {
		org.junit.jupiter.api.Assertions.fail(
				"Intentional CI verification failure"
		);
	}

}
