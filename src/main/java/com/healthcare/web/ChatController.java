package com.healthcare.web;

import com.healthcare.dto.chat.ChatDtos;
import com.healthcare.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    // (1) 매칭별 스레드 생성/조회
    @PostMapping("/threads")
    public ResponseEntity<ChatDtos.ThreadResponse> createThread(@RequestBody ChatDtos.CreateThreadRequest req) {
        var t = service.createOrGetThread(req.matchId);
        return ResponseEntity.ok(new ChatDtos.ThreadResponse(t.getId(), t.getMatchId()));
    }

    // (2) 메시지 전송
    @PostMapping("/threads/{threadId}/messages")
    public ResponseEntity<Long> sendMessage(@PathVariable Long threadId,
                                            @RequestBody com.healthcare.dto.chat.ChatDtos.SendMessageRequest req,
                                            com.healthcare.security.SecurityUtil securityUtil) {
        Long senderAcc = securityUtil.currentAccountId(); // ✅ 토큰에서
        var m = service.sendMessage(threadId, senderAcc, req.content);
        return ResponseEntity.ok(m.getId());
    }


    // (3) 메시지 목록 조회 (페이지)
    @GetMapping("/threads/{threadId}/messages")
    public ResponseEntity<ChatDtos.PageResponse<ChatDtos.MessageView>> getMessages(
            @PathVariable Long threadId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "false") boolean includeHidden) {

        var pageObj = service.getMessages(threadId, page, size);
        var list = pageObj.getContent().stream()
                .filter(m -> includeHidden || !m.isHidden())
                .map(m -> new ChatDtos.MessageView(m.getId(), m.getSenderAcc(), m.getContent(), m.isHidden(), m.getCreatedAt()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ChatDtos.PageResponse<>(
                list, pageObj.getNumber(), pageObj.getSize(), pageObj.getTotalElements(), pageObj.getTotalPages(), pageObj.isLast()
        ));
    }

    // (4) 메시지 숨김/해제
    @PostMapping("/messages/{messageId}/hide")
    public ResponseEntity<Long> hideMessage(@PathVariable Long messageId, @RequestBody ChatDtos.HideRequest req) {
        var m = service.hideMessage(messageId, req.hidden);
        return ResponseEntity.ok(m.getId());
    }
}
