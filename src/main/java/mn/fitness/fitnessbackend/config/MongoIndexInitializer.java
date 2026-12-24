package mn.fitness.fitnessbackend.config;

import mn.fitness.fitnessbackend.auth.AppUser;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexInitializer {

    @Bean
    ApplicationRunner ensureUserEmailIndex(MongoTemplate mongoTemplate) {
        return args -> mongoTemplate.indexOps(AppUser.class)
                .createIndex(new Index()
                        .on("email", Sort.Direction.ASC)
                        .unique()
                        .named("users_email_unique"));
    }
}
