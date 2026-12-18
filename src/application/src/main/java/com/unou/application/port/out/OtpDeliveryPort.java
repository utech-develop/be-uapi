package com.unou.application.port.out;

public interface OtpDeliveryPort {
    /** Returns the code only for explicitly enabled development delivery. */
    String send(String phone, String code);
}
