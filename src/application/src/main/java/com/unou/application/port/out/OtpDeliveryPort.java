package com.unou.application.port.out;

public interface OtpDeliveryPort {
    /** Allows a non-production adapter to choose a fixed challenge code. */
    default String challengeCode(String generatedCode) { return generatedCode; }

    /** Returns the code only when development exposure is explicitly enabled. */
    String send(String phone, String code);
}
