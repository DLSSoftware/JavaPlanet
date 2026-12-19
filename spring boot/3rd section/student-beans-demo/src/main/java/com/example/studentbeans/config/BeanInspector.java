package com.example.studentbeans.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Arrays;

// @Component -> generic bean. Prints our beans at startup so you can SEE the container.
@Component
public class BeanInspector implements CommandLineRunner {

    private final ApplicationContext context;

    public BeanInspector(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) {
        System.out.println("===== Application beans in the Spring container =====");
        Arrays.stream(context.getBeanDefinitionNames())
                .filter(n -> {
                    Class<?> type = context.getType(n);
                    return n.equals("appStartedAt")
                            || (type != null && type.getName().startsWith("com.example.studentbeans"));
                })
                .sorted()
                .forEach(n -> System.out.println(" -> " + n + " : " + context.getType(n).getSimpleName()));
        System.out.println(context.getBean("appStartedAt"));
    }
}
