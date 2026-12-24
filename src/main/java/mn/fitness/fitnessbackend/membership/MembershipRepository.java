package mn.fitness.fitnessbackend.membership;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface MembershipRepository extends MongoRepository<Membership, String> {
    List<Membership> findByStatusIgnoreCase(String status);

    java.util.Optional<Membership> findByNameIgnoreCase(String name);
}