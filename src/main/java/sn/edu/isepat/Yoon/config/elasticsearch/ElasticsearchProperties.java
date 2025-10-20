




package sn.edu.isepat.Yoon.config.elasticsearch;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "elasticsearch")
public class ElasticsearchProperties {

    private String host = "localhost";
    private int port = 9200;
    private String username;
    private String password;
    private int connectionTimeout = 5000;
    private int socketTimeout = 30000;

    private Index index = new Index();
    private Bulk bulk = new Bulk();

    @Data
    public static class Index {
        private int numberOfShards = 2;
        private int numberOfReplicas = 1;
        private String refreshInterval = "1s";
    }

    @Data
    public static class Bulk {
        private int actions = 1000;
        private long sizeInMb = 5;
        private int concurrentRequests = 1;
        private String flushInterval = "10s";
    }
}
