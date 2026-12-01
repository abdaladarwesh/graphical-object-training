package edu.ntg.backend.backend.dto;

public class LoginResponse {
    private String fullName;
    private String sessionId;
    private String email;
    private NTGError error;

    public LoginResponse(){}

    public LoginResponse(String fullName, String sessionId, String email, NTGError error) {
        this.fullName = fullName;
        this.sessionId = sessionId;
        this.email = email;
        this.error = error;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public NTGError getError() {
        return error;
    }

    public void setError(NTGError error) {
        this.error = error;
    }
}
