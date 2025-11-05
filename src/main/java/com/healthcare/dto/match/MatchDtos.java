package com.healthcare.dto.match;

public class MatchDtos {

    public static class RequestCreate {
        public Long userId;      // user_profile.id
        public Long trainerId;   // trainer_profile.id
        public String requestedBy; // "USER" | "TRAINER"
    }

    public static class ReasonRequest {
        public String reason;
    }

    public static class SimpleResponse {
        public Long id;
        public String status;
        public SimpleResponse(Long id, String status) {
            this.id = id; this.status = status;
        }
    }
}
