package bank;

import com.intuit.karate.junit5.Karate;

class ClientesApiTest {

    @Karate.Test
    Karate ejecutarApi() {
        return Karate.run("classpath:bank/clientes.feature");
    }
}
