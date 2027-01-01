
package com.restaurant.configserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.cloud.config.server.git.uri=https://github.com/AAU-CTBE-SiTE/EAD-project-yadeni-getu-ugr-7202-16-config.git",
        "spring.cloud.config.server.git.username=",
        "spring.cloud.config.server.git.password=",
        "spring.cloud.config.server.git.clone-on-start=false"
})
class ConfigServerApplicationTests {

    @Test
    void contextLoads() {
    }

}
