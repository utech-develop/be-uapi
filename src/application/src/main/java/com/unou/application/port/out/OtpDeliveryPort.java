package com.unou.application.port.out;

public interface OtpDeliveryPort {
    /** Returns the code only when development exposure is explicitly enabled. */
    String send(String phone, String code);
}
