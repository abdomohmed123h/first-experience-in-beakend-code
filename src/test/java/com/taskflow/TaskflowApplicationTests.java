package com.taskflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "taskflow.bootstrap-admin.enabled=false")
class TaskflowApplicationTests {

    @Test
    void contextLoads() {
    }

}
