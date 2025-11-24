package de.route404.busflotten;

import org.testcontainers.containers.MySQLContainer;

public class SharedMySQLContainer extends MySQLContainer<SharedMySQLContainer> {

    private static final String IMAGE = "mysql:8.0";

    // Echte Singleton-Instanz für die komplette JVM
    private static final SharedMySQLContainer INSTANCE =
            new SharedMySQLContainer()
                    .withDatabaseName("fahrzeuge_db")
                    .withUsername("root")
                    .withPassword("");

    private SharedMySQLContainer() {
        super(IMAGE);
    }

    public static SharedMySQLContainer getInstance() {
        return INSTANCE;
    }
}

