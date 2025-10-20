



package sn.edu.isepat.Yoon.config.elasticsearch;

import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

import javax.net.ssl.SSLContext;
import java.time.Duration;


@Configuration
@EnableElasticsearchRepositories(basePackages = "sn.edu.isepat.Yoon.repositories.elasticsearch")
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    @Value("${elasticsearch.uris}")
    private String uris;

    @Value("${elasticsearch.username:}")
    private String username;

    @Value("${elasticsearch.password:}")
    private String password;

    @Value("${elasticsearch.connection-timeout:5000}")
    private int connectionTimeout;

    @Value("${elasticsearch.socket-timeout:30000}")
    private int socketTimeout;


        @Override
        public ClientConfiguration clientConfiguration() {
            try {
                SSLContext sslContext = SSLContextBuilder.create()
                        .loadTrustMaterial(new TrustAllStrategy())
                        .build();

                return ClientConfiguration.builder()
                        .connectedTo("localhost:9200")
                        .usingSsl(sslContext)
                        .withBasicAuth("elastic", "UwoT*3801SZWl-Z6La9z")
                        .withConnectTimeout(Duration.ofSeconds(5))
                        .withSocketTimeout(Duration.ofSeconds(30))
                        .build();
            } catch (Exception e) {
                throw new RuntimeException("Failed to create SSL context", e);
            }
        }
    }