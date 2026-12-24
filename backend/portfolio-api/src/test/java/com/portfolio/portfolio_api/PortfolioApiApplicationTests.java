package com.portfolio.portfolio_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PortfolioApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
