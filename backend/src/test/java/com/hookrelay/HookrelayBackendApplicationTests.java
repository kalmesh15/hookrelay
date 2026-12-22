package com.hookrelay;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class HookrelayBackendApplicationTests {


	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void shouldConnectToTestDatabase() {

		String databaseName = jdbcTemplate.queryForObject(
				"SELECT DATABASE()",
				String.class
		);

		assertEquals("hookrelay_test", databaseName);
	}

}
