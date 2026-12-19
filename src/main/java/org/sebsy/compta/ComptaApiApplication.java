package org.sebsy.compta;

import org.sebsy.compta.service.Catalogue.CatalogueService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@SpringBootApplication
public class ComptaApiApplication implements CommandLineRunner {

    private final CatalogueService dao;

    public ComptaApiApplication(CatalogueService dao) {
        this.dao = dao;
    }

    public static void main(String[] args) {
        SpringApplication.run(ComptaApiApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        dao.tous().forEach(System.out::println);
    }
}
