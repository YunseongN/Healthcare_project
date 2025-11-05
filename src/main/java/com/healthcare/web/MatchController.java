package com.healthcare.web;

import com.healthcare.domain.Match;
import com.healthcare.dto.match.MatchDtos;
import com.healthcare.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService service;

    public MatchController(MatchService service) {
        this.service = service;
    }

    // 매칭 요청 생성
    @PostMapping("/request")
    public ResponseEntity<MatchDtos.SimpleResponse> request(@RequestBody MatchDtos.RequestCreate req) {
        var m = service.createRequest(req);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 승인(트레이너)
    @PostMapping("/{id}/accept")
    public ResponseEntity<MatchDtos.SimpleResponse> accept(@PathVariable Long id) {
        var m = service.accept(id);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 시작(IN_PROGRESS 전환)
    @PostMapping("/{id}/start")
    public ResponseEntity<MatchDtos.SimpleResponse> start(@PathVariable Long id) {
        var m = service.start(id);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 종료(사유)
    @PostMapping("/{id}/end")
    public ResponseEntity<MatchDtos.SimpleResponse> end(@PathVariable Long id,
                                                        @RequestBody MatchDtos.ReasonRequest req) {
        var m = service.end(id, req.reason);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 거절(사유)
    @PostMapping("/{id}/reject")
    public ResponseEntity<MatchDtos.SimpleResponse> reject(@PathVariable Long id,
                                                           @RequestBody MatchDtos.ReasonRequest req) {
        var m = service.reject(id, req.reason);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 강제 종료(사유)
    @PostMapping("/{id}/force-end")
    public ResponseEntity<MatchDtos.SimpleResponse> forceEnd(@PathVariable Long id,
                                                             @RequestBody MatchDtos.ReasonRequest req) {
        var m = service.forceEnd(id, req.reason);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 차단(사유)
    @PostMapping("/{id}/block")
    public ResponseEntity<MatchDtos.SimpleResponse> block(@PathVariable Long id,
                                                          @RequestBody MatchDtos.ReasonRequest req) {
        var m = service.block(id, req.reason);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 신고(사유)
    @PostMapping("/{id}/report")
    public ResponseEntity<MatchDtos.SimpleResponse> report(@PathVariable Long id,
                                                           @RequestBody MatchDtos.ReasonRequest req) {
        var m = service.report(id, req.reason);
        return ResponseEntity.ok(new MatchDtos.SimpleResponse(m.getId(), m.getStatus().name()));
    }

    // 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<Match> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.get(id));
    }
}
