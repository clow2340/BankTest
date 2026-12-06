package bank;

import com.intuit.karate.junit5.Karate;

class IntegracionApiTest {

    @Karate.Test
    Karate ejecutarApi() {
        return Karate.run("classpath:bank/integracion.feature");
    }
}
