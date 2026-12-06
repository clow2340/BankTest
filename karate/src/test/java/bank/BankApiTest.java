package bank;

import com.intuit.karate.junit5.Karate;

class BankApiTest {

    @Karate.Test
    Karate apiBancaria() {
        return Karate.run("classpath:bank/banking.feature");
    }
}
