package com.unou.presentation.rest.controller.travel.customer;

import com.unou.application.port.in.GetGuideArticleUseCase;
import com.unou.application.port.in.ListGuideArticlesUseCase;
import com.unou.application.port.in.ManageGuideArticlesUseCase;
import com.unou.application.dto.command.SaveGuideArticleCommand;
import com.unou.application.dto.result.TravelResults.GuideArticleResult;
import com.unou.presentation.rest.request.travel.SaveGuideArticleRequest;
import com.unou.presentation.rest.response.travel.GuideArticleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/guides")
@RequiredArgsConstructor
public class GuideArticleController {
    private final ListGuideArticlesUseCase listArticles;
    private final GetGuideArticleUseCase getArticle;
    private final ManageGuideArticlesUseCase manageArticles;
    @Operation(summary = "Tìm bài cẩm nang")
    @GetMapping public List<GuideArticleResponse> list(@RequestParam(required = false) String category,
                                                       @RequestParam(required = false) String keyword) {
        return listArticles.execute(category, keyword).stream().map(this::toResponse).toList();
    }
    @Operation(summary = "Xem bài cẩm nang")
    @GetMapping("/{slug}") public GuideArticleResponse get(@PathVariable String slug) { return toResponse(getArticle.execute(slug)); }
    @Operation(summary = "Tạo bài cẩm nang")
    @PostMapping("/admin") public ResponseEntity<GuideArticleResponse> create(@Valid @RequestBody SaveGuideArticleRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(manageArticles.save(command(null, r))));
    }
    @Operation(summary = "Cập nhật bài cẩm nang")
    @PutMapping("/admin/{id}") public GuideArticleResponse update(@PathVariable Long id, @Valid @RequestBody SaveGuideArticleRequest r) {
        return toResponse(manageArticles.save(command(id, r)));
    }
    private SaveGuideArticleCommand command(Long id, SaveGuideArticleRequest r) {
        return new SaveGuideArticleCommand(id, r.categoryId(), r.destinationId(), r.slug(), r.title(), r.summary(), r.content(),
                r.coverUrl(), r.readingMinutes(), r.status().toUpperCase(), r.actorUserId());
    }
    private GuideArticleResponse toResponse(GuideArticleResult a) {
        return new GuideArticleResponse(a.id(), a.slug(), a.title(), a.summary(), a.content(), a.coverUrl(),
                a.readingMinutes(), a.categorySlug(), a.categoryName(), a.destinationSlug(), a.destinationName(), a.publishedAt());
    }
}

