package com.suvrat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class SpringBootSecurityApplicationTest {

    @MockBean
    private SpringBootSecurityApplication springBootSecurityApplication;

    @Test
    void mainTest() {
        SpringBootSecurityApplication.main(new String[]{""});
    }

    @Test
    void initTest() {
        springBootSecurityApplication.init();
    }
}