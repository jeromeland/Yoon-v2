package sn.edu.isepat.Yoon.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration pour les statistiques
 * Active les tâches asynchrones et planifiées
 */
@Configuration
@EnableScheduling  // Active les tâches planifiées (@Scheduled)
@EnableAsync       // Active les méthodes asynchrones (@Async)
public class StatistiquesConfiguration {

    /**
     * Configuration du pool de threads pour les tâches asynchrones
     * Utilisé pour enregistrer les statistiques sans bloquer les requêtes
     */
    @Bean(name = "statistiquesTaskExecutor")
    public Executor statistiquesTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("stats-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }

    /**
     * ObjectMapper pour la sérialisation JSON des statistiques
     */
    @Bean
    public ObjectMapper statistiquesObjectMapper() {
        return new ObjectMapper();
    }
}