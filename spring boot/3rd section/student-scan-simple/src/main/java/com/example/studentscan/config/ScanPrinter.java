package com.example.studentscan.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import java.util.Arrays;

// A @Component too - found by scanning. Prints every scanned bean at startup.
@Component
public class ScanPrinter implements CommandLineRunner {

    private final ApplicationContext context;

    public ScanPrinter(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) {
        System.out.println("===== Beans found by component scanning =====");
        Arrays.stream(context.getBeanDefinitionNames())
                .filter(n -> context.getType(n) != null
                        && ClassUtils.getUserClass(context.getType(n)).getName().startsWith("com.example"))
                .sorted()
                .forEach(n -> System.out.println(" -> " + n + "  (" + ClassUtils.getUserClass(context.getType(n)).getPackageName() + ")"));
        System.out.println("=============================================");
    }
}
