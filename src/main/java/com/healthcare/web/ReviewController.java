package com.healthcare.web;

import com.healthcare.domain.Review;
import com.healthcare.dto.review.ReviewDtos;
import com.healthcare.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    // 생성
    @PostMapping
    public ResponseEntity<Long> create(@RequestBody ReviewDtos.CreateRequest req) {
        var r = service.create(req);
        return ResponseEntity.ok(r.getId());
    }

    // 수정 (작성자 userId를 쿼리로 임시 전달; JWT 붙이면 서버에서 추출)
    @PatchMapping("/{id}")
    public ResponseEntity<Long> update(@PathVariable Long id,
                                       @RequestBody com.healthcare.dto.review.ReviewDtos.UpdateRequest req,
                                       com.healthcare.security.SecurityUtil securityUtil) {
        Long userId = securityUtil.currentAccountId(); // 주의: 여기서는 accountId가 아니라 user_profile.id가 필요하면 매핑 로직 추가 필요
        // 현재 스키마에선 Review.user_id = user_profile.id 이므로, 계정 → user_profile 매핑 서비스가 필요.
        // 임시로 accountId를 userId로 사용 중이라면 그대로 두고, 실제 환경에선 accountId → user_profile.id 변환 서비스 추가.
        var r = service.update(id, userId, req);
        return ResponseEntity.ok(r.getId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       com.healthcare.security.SecurityUtil securityUtil) {
        Long userId = securityUtil.currentAccountId();
        service.delete(id, userId);
        return ResponseEntity.noContent().build();
    }


    // 매칭별 단건 조회
    @GetMapping("/matches/{matchId}")
    public ResponseEntity<ReviewDtos.ReviewView> getByMatch(@PathVariable Long matchId) {
        var r = service.getByMatch(matchId);
        return ResponseEntity.ok(toView(r));
    }

    // 트레이너별 목록 + 요약(평점/개수)
    @GetMapping("/trainers/{trainerId}")
    public ResponseEntity<ReviewDtos.PageResponse<ReviewDtos.ReviewView>> pageByTrainer(
            @PathVariable Long trainerId,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="10") int size) {

        var pg = service.pageByTrainer(trainerId, page, size);
        var list = pg.getContent().stream().map(this::toView).collect(Collectors.toList());
        var summary = new ReviewDtos.PageSummary(service.avgRating(trainerId), service.countByTrainer(trainerId));
        return ResponseEntity.ok(new ReviewDtos.PageResponse<>(
                list, pg.getNumber(), pg.getSize(), pg.getTotalElements(), pg.getTotalPages(), pg.isLast(), summary
        ));
    }

    private ReviewDtos.ReviewView toView(Review r) {
        Long author = r.isAnonymous() ? null : r.getUserId();
        return new ReviewDtos.ReviewView(
                r.getId(), r.getTrainerId(),
                r.getRating().doubleValue(), r.getContent(),
                r.isAnonymous(), author, r.getCreatedAt(), r.getEditableUntil()
        );
    }
}
