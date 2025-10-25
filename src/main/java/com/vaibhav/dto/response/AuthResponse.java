package com.vaibhav.dto.response;

public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    // constructor, getters
    
	public String getAccessToken() {
		return accessToken;
	}
	public AuthResponse(String accessToken, String refreshToken) {
		this.accessToken = accessToken;
		this.refreshToken = refreshToken;
	}
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}
	public String getRefreshToken() {
		return refreshToken;
	}
	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
}

