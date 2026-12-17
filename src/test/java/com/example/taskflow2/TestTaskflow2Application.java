package com.example.taskflow2;

import org.springframework.boot.SpringApplication;

public class TestTaskflow2Application {

    public static void main(String[] args) {
        SpringApplication.from(Taskflow2Application::main).with(TestcontainersConfiguration.class).run(args);
    }

}
