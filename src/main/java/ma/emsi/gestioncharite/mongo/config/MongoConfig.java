package ma.emsi.gestioncharite.mongo.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Configuration MongoDB + GridFS.
 *
 * - MongoDB stocke : logs d'activité, métadonnées médias
 * - GridFS stocke  : les fichiers binaires (images, vidéos) des actions
 *
 * Les repositories MongoDB sont dans le package mongo.repositories,
 * séparés des repositories JPA pour éviter tout conflit Spring Data.
 */
@Configuration
@EnableMongoAuditing               // active @CreatedDate sur ActionLog.timestamp
@EnableAsync                       // active @Async sur ActionLogService.log()
@EnableMongoRepositories(
        basePackages = "ma.emsi.gestioncharite.mongo.repositories"
)
public class MongoConfig extends AbstractMongoClientConfiguration {

    @Value("${spring.data.mongodb.uri:mongodb://localhost:27017/gestioncharite}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database:gestioncharite}")
    private String databaseName;

    @Override
    protected String getDatabaseName() {
        return databaseName;
    }

    @Override
    public MongoClient mongoClient() {
        return MongoClients.create(mongoUri);
    }

    @Bean
    public GridFsTemplate gridFsTemplate() throws Exception {
        return new GridFsTemplate(mongoDbFactory(), mappingMongoConverter());
    }

    @Bean
    public MongoTemplate mongoTemplate() {
        return new MongoTemplate(mongoClient(), databaseName);
    }
}
