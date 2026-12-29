package com.unou.application.dto.result;

import com.unou.application.dto.command.OtpChannel;

public record OtpRequestResult(long expiresInSeconds, OtpChannel channel, String developmentCode) {}
