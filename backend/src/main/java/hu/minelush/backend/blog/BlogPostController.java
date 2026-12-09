package hu.minelush.backend.blog;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blog")
public class BlogPostController {
    private final BlogPostRepository repository;

    public BlogPostController(BlogPostRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/latest")
    public List<BlogPostSummaryResponse> listLatest() {
        return repository.findTop3ByOrderByPublishedAtDescIdDesc().stream()
            .map(BlogPostSummaryResponse::from)
            .toList();
    }
}