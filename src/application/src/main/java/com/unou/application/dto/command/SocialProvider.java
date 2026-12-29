package com.unou.application.dto.command;

/** Nhà cung cấp đăng nhập mạng xã hội được hỗ trợ. */
public enum SocialProvider {
    GOOGLE("Google"),
    FACEBOOK("Facebook");

    private final String label;

    SocialProvider(String label) { this.label = label; }

    public String label() { return label; }
}
