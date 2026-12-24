package com.unou.application.dto.command;

public record BusinessSignupCommand(String accountType, String fullName, String phone, String email,
                                    String companyName, String companyType, String inviteCode,
                                    boolean termsAccepted, String ip, String userAgent) {}
