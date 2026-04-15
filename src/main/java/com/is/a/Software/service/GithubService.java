package com.is.a.Software.service;

public interface GithubService {
    String getGithubRedirectUrl(String redirectUri, String state);
    String handleCallback(String code, String mode, String redirectUri, com.is.a.Software.entity.User user, String token);
    boolean verifyStar(String username, String accessToken);
   
}