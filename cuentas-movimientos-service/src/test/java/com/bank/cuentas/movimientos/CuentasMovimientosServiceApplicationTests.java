package com.bank.cuentas.movimientos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

@EnabledIfEnvironmentVariable(named = "MYSQL_TEST_URL", matches = ".+")
@SpringBootTest
class CuentasMovimientosServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
