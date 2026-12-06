package bank;

import com.intuit.karate.junit5.Karate;

class CuentasApiTest {

    @Karate.Test
    Karate ejecutarApi() {
        return Karate.run("classpath:bank/cuentas.feature");
    }
}
