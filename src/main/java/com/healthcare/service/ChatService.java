package com.healthcare.service;

import com.healthcare.domain.ChatMessage;
import com.healthcare.domain.ChatThread;
import com.healthcare.dto.chat.ChatDtos;
import com.healthcare.repository.ChatMessageRepository;
import com.healthcare.repository.ChatThreadRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private final ChatThreadRepository threadRepo;
    private final ChatMessageRepository messageRepo;

    public ChatService(ChatThreadRepository threadRepo, ChatMessageRepository messageRepo) {
        this.threadRepo = threadRepo;
        this.messageRepo = messageRepo;
    }

    /** 매칭당 1개 스레드 생성 (있으면 그대로 반환) */
    @Transactional
    public ChatThread createOrGetThread(Long matchId) {
        return threadRepo.findByMatchId(matchId).orElseGet(() -> {
            var t = new ChatThread();
            t.setMatchId(matchId);
            return threadRepo.save(t);
        });
    }

    /** 메시지 전송 */
    @Transactional
    public ChatMessage sendMessage(Long threadId, Long senderAcc, String content) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("content is blank");
        var t = threadRepo.findById(threadId).orElseThrow();
        var m = new ChatMessage();
        m.setThreadId(t.getId());
        m.setSenderAcc(senderAcc);
        m.setContent(content);
        return messageRepo.save(m);
    }

    /** 메시지 숨김/해제 (모더레이션) */
    @Transactional
    public ChatMessage hideMessage(Long messageId, boolean hidden) {
        var m = messageRepo.findById(messageId).orElseThrow();
        m.setHidden(hidden);
        return m;
    }

    /** 메시지 페이지 조회 (오름차순 시간 정렬) */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<ChatMessage> getMessages(Long threadId, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        return messageRepo.findByThreadIdOrderByCreatedAtAsc(threadId, pageable);
    }
}
