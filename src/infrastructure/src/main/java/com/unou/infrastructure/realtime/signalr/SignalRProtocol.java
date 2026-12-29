package com.unou.infrastructure.realtime.signalr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.List;

/** Mã hóa / giải mã khung tin của giao thức SignalR JSON. Mỗi tin kết thúc bằng ký tự 0x1E. */
final class SignalRProtocol {
    static final char RECORD_SEPARATOR = '\u001e';

    static final int INVOCATION = 1;
    static final int STREAM_ITEM = 2;
    static final int COMPLETION = 3;
    static final int STREAM_INVOCATION = 4;
    static final int CANCEL_INVOCATION = 5;
    static final int PING = 6;
    static final int CLOSE = 7;

    static final String HANDSHAKE_OK = "{}" + RECORD_SEPARATOR;
    static final String PING_FRAME = "{\"type\":6}" + RECORD_SEPARATOR;

    private SignalRProtocol() {}

    /** Tách các tin hoàn chỉnh khỏi buffer; phần chưa đủ (chưa gặp 0x1E) được giữ lại trong buffer. */
    static List<String> drainRecords(StringBuilder buffer) {
        List<String> records = new ArrayList<>();
        int start = 0;
        for (int i = 0; i < buffer.length(); i++) {
            if (buffer.charAt(i) == RECORD_SEPARATOR) {
                records.add(buffer.substring(start, i));
                start = i + 1;
            }
        }
        buffer.delete(0, start);
        return records;
    }

    static String invocation(ObjectMapper json, String target, Object argument) {
        ObjectNode node = json.createObjectNode();
        node.put("type", INVOCATION);
        node.put("target", target);
        node.putArray("arguments").add(json.valueToTree(argument));
        return node + String.valueOf(RECORD_SEPARATOR);
    }

    static String completionError(ObjectMapper json, String invocationId, String error) {
        ObjectNode node = json.createObjectNode();
        node.put("type", COMPLETION);
        node.put("invocationId", invocationId);
        node.put("error", error);
        return node + String.valueOf(RECORD_SEPARATOR);
    }

    static String handshakeError(ObjectMapper json, String error) {
        ObjectNode node = json.createObjectNode();
        node.put("error", error);
        return node + String.valueOf(RECORD_SEPARATOR);
    }

    static String close(ObjectMapper json, String error, boolean allowReconnect) {
        ObjectNode node = json.createObjectNode();
        node.put("type", CLOSE);
        if (error != null) node.put("error", error);
        node.put("allowReconnect", allowReconnect);
        return node + String.valueOf(RECORD_SEPARATOR);
    }

    static int type(JsonNode message) {
        return message.path("type").asInt(-1);
    }
}
