package com.unou.application.dto.result;

import com.unou.application.dto.command.OtpChannel;
import java.util.List;

public record SignupResult(long signupId, int otpExpiresInSeconds, List<OtpChannel> otpChannels, String developmentCode) {}
