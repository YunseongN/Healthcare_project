package com.healthcare.dto.auth;

public class AuthDtos {

    // 회원가입 요청
    public static class SignupRequest {
        public String username;
        public String password;
        public String role; // "USER" / "TRAINER" / "ADMIN"
    }

    // 로그인 요청
    public static class LoginRequest {
        public String username;
        public String password;
    }

    // 토큰 응답
    public static class TokenResponse {
        public String token;
        public String username;
        public String role;

        public TokenResponse(String token, String username, String role) {
            this.token = token;
            this.username = username;
            this.role = role;
        }
    }
}
