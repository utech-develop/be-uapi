package com.unou.infrastructure.realtime.signalr;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SignalRProtocolTest {
    private static final char RS = SignalRProtocol.RECORD_SEPARATOR;
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void drainRecordsKeepsIncompleteTailForNextFrame() {
        var buffer = new StringBuilder("{\"protocol\":\"json\",\"version\":1}" + RS + "{\"type\":6}" + RS + "{\"ty");

        assertEquals(List.of("{\"protocol\":\"json\",\"version\":1}", "{\"type\":6}"), SignalRProtocol.drainRecords(buffer));
        assertEquals("{\"ty", buffer.toString());

        buffer.append("pe\":7}" + RS);
        assertEquals(List.of("{\"type\":7}"), SignalRProtocol.drainRecords(buffer));
        assertEquals(0, buffer.length());
    }

    @Test
    void invocationFrameMatchesHubProtocol() throws Exception {
        String frame = SignalRProtocol.invocation(json, "UnreadCountChanged", Map.of("unread", 3));

        assertEquals(RS, frame.charAt(frame.length() - 1));
        var node = json.readTree(frame.substring(0, frame.length() - 1));
        assertEquals(1, node.get("type").asInt());
        assertEquals("UnreadCountChanged", node.get("target").asText());
        assertEquals(3, node.get("arguments").get(0).get("unread").asInt());
        assertFalse(node.has("invocationId"), "server-to-client notifications are non-blocking");
    }

    @Test
    void completionAndCloseFrames() throws Exception {
        var completion = json.readTree(strip(SignalRProtocol.completionError(json, "42", "boom")));
        assertEquals(3, completion.get("type").asInt());
        assertEquals("42", completion.get("invocationId").asText());
        assertEquals("boom", completion.get("error").asText());

        var close = json.readTree(strip(SignalRProtocol.close(json, "timeout", false)));
        assertEquals(7, close.get("type").asInt());
        assertFalse(close.get("allowReconnect").asBoolean());
    }

    private static String strip(String frame) {
        return frame.substring(0, frame.length() - 1);
    }
}
