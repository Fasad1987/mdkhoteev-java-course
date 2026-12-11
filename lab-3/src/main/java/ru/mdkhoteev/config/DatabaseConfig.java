package ru.mdkhoteev.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.mdkhoteev.repository.ConnectionFactory;
import ru.mdkhoteev.repository.DatabaseMigrator;

@Configuration
public class DatabaseConfig {

    private final String url;
    private final String user;
    private final String password;
    private final String schema;

    public DatabaseConfig(@Value("${db.url}") String url,
                          @Value("${db.user}") String user,
                          @Value("${db.password}") String password,
                          @Value("${db.schema}") String schema) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.schema = schema;
    }

    @Bean
    public ConnectionFactory connectionFactory() {
        return new ConnectionFactory(url, user, password, schema);
    }

    @Bean
    public DatabaseMigrator databaseMigrator() {
        return new DatabaseMigrator(url, user, password, schema);
    }

    @Bean
    public ApplicationRunner migrationsRunner(DatabaseMigrator databaseMigrator,
                                              ConnectionFactory connectionFactory) {
        return args -> {
            databaseMigrator.runMigrations();
            Runtime.getRuntime().addShutdownHook(new Thread(connectionFactory::close));
        };
    }
}
