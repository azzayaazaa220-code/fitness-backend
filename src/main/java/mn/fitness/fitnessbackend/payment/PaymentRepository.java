
package mn.fitness.fitnessbackend.payment;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {
    List<Payment> findByMemberIdOrderByRequestedAtDesc(String memberId);

    List<Payment> findAllByOrderByRequestedAtDesc();
}
