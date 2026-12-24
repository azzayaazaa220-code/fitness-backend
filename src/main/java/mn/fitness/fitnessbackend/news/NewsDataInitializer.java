package mn.fitness.fitnessbackend.news;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("dev")
public class NewsDataInitializer implements ApplicationRunner {

    private final NewsRepository newsRepository;

    public NewsDataInitializer(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (newsRepository.count() != 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        newsRepository.saveAll(List.of(
                article(
                        "dev-workout-consistency",
                        "Тогтмол дасгалын ач холбогдол",
                        "Бага багаар тогтмол дасгал хийх нь урт хугацааны ахиц гаргахад тусална.",
                        "Дасгалын ачааллаа өөрийн бэлтгэлийн түвшинд тохируулж, долоо хоногийн турш тогтмол хуваарь баримтлаарай. Дасгалын өмнө халаалт хийж, биеэ сэргээх хугацаа өгөх нь чухал.",
                        "WORKOUT",
                        "https://images.unsplash.com/photo-1534438327276-14e5300c3a48",
                        now.minusDays(4)),
                article(
                        "dev-nutrition-basics",
                        "Бэлтгэлийн үеийн хооллолтын үндэс",
                        "Тэнцвэртэй хоол, ус, амралт нь дасгалын хөтөлбөрийн нэг хэсэг.",
                        "Өдөр тутмын хоолондоо төрөл бүрийн хүнсний бүлгийг оруулж, ус тогтмол уугаарай. Хувь хүний хэрэгцээ өөр тул эрүүл мэндийн онцгой нөхцөлд мэргэжлийн зөвлөгөө аваарай.",
                        "NUTRITION",
                        "https://images.unsplash.com/photo-1490645935967-10de6ba17061",
                        now.minusDays(3)),
                article(
                        "dev-recovery-and-sleep",
                        "Сэргэлт ба нойр",
                        "Амралтын өдөр, чанартай нойр нь дасгалын төлөвлөгөөг тэнцвэржүүлнэ.",
                        "Бэлтгэлийн ачааллыг аажмаар нэмэгдүүлж, амралтын өдрүүдээ төлөвлөгөөндөө оруулаарай. Удаан үргэлжилсэн өвдөлт эсвэл зовиур байвал дасгалаа зогсоож мэргэжлийн хүнээс зөвлөгөө авна уу.",
                        "HEALTH",
                        "https://images.unsplash.com/photo-1506126613408-eca07ce68773",
                        now.minusDays(2)),
                article(
                        "dev-training-tips",
                        "Дасгалын зорилгоо жижиг алхмаар төлөвлөх нь",
                        "Хэмжиж болох зорилго тавьж, ахицаа тогтмол тэмдэглээрэй.",
                        "Нэг дор олон өөрчлөлт хийхийн оронд долоо хоногийн давтамж эсвэл дасгалын хугацаагаа бодитой тогтоогоорой. Хийсэн дасгалуудаа тэмдэглэх нь хэвшлээ ажиглахад тусална.",
                        "FITNESS_TIPS",
                        "https://images.unsplash.com/photo-1517836357463-d25dfeac3438",
                        now.minusDays(1)),
                article(
                        "dev-club-welcome",
                        "Gladiators Fitness Club-ийн мэдээ",
                        "Манай клубын шинэ мэдээлэл, үйл ажиллагааг эндээс дагаарай.",
                        "Клубын хуваарь болон үйлчилгээтэй холбоотой шинэчлэлүүдийг энэ хэсэгт нийтэлнэ. Дэлгэрэнгүй мэдээллийг клубын ажилтнуудаас лавлана уу.",
                        "CLUB_NEWS",
                        "https://images.unsplash.com/photo-1571902943202-507ec2618e8f",
                        now)
        ));
    }

    private News article(
            String id,
            String title,
            String summary,
            String content,
            String category,
            String imageUrl,
            LocalDateTime createdAt) {
        News news = new News();
        news.setId(id);
        news.setTitle(title);
        news.setSummary(summary);
        news.setContent(content);
        news.setCategory(category);
        news.setImageUrl(imageUrl);
        news.setAuthor("Gladiators Fitness Club");
        news.setActive(true);
        news.setCreatedAt(createdAt);
        news.setUpdatedAt(createdAt);
        return news;
    }
}
