package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.dto.result.StoredFileContent;
import com.unou.application.dto.result.StoredFileResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.out.FileStoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Component
public class R2FileStorageAdapter implements FileStoragePort {
    private static final DateTimeFormatter AMZ_DATE = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);
    private final JdbcClient db;
    private final HttpClient http;
    private final String endpoint;
    private final String bucket;
    private final String region;
    private final String accessKey;
    private final String secretKey;

    public R2FileStorageAdapter(JdbcClient db,
            @Value("${storage.r2.endpoint}") String endpoint,
            @Value("${storage.r2.bucket}") String bucket,
            @Value("${storage.r2.region:auto}") String region,
            @Value("${storage.r2.access-key-id:}") String accessKey,
            @Value("${storage.r2.secret-access-key:}") String secretKey) {
        this.db = db;
        this.http = HttpClient.newHttpClient();
        this.endpoint = endpoint;
        this.bucket = bucket;
        this.region = region;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
    }

    @Override @Transactional
    public StoredFileResult upload(Long companyId, String purpose, String fileName, String mimeType, byte[] content, Long actorUserId) {
        requireConfiguration();
        if (db.sql("select id from org_company where id=?").param(companyId).query(Long.class).optional().isEmpty())
            throw new ApplicationException("Không tìm thấy doanh nghiệp.");
        String key = companyId + "/" + purpose.toLowerCase() + "/" + UUID.randomUUID();
        put("PUT", key, content, mimeType);
        try {
            return db.sql("insert into sys_file(company_id,storage,bucket,object_key,file_name,mime_type,size_bytes,purpose,visibility,created_by,updated_by) values (:company,'S3',:bucket,:key,:name,:mime,:size,:purpose,case when :purpose='TOUR_IMAGE' then 'PUBLIC' else 'PRIVATE' end,:actor,:actor) returning id,company_id,file_name,mime_type,size_bytes,purpose")
                    .param("company", companyId).param("bucket", bucket).param("key", key).param("name", fileName)
                    .param("mime", mimeType).param("size", content.length).param("purpose", purpose).param("actor", actorUserId)
                    .query(StoredFileResult.class).single();
        } catch (RuntimeException ex) {
            try { put("DELETE", key, new byte[0], "application/octet-stream"); } catch (RuntimeException ignored) { }
            throw ex;
        }
    }

    @Override @Transactional(readOnly = true)
    public StoredFileContent download(Long fileId, Long companyId, String purpose) {
        requireConfiguration();
        var metadata = db.sql("select bucket,object_key,file_name,mime_type from sys_file where id=:id and company_id=:company and purpose=:purpose and (:purpose<>'TOUR_IMAGE' or visibility='PUBLIC')")
                .param("id", fileId).param("company", companyId).param("purpose", purpose).query((rs, n) -> new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)}).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy tệp."));
        if (!metadata[0].equals(bucket)) throw new ApplicationException("Tệp không thuộc bucket đang cấu hình.");
        return new StoredFileContent(metadata[2], metadata[3], put("GET", metadata[1], new byte[0], metadata[3]));
    }

    private byte[] put(String method, String key, byte[] body, String contentType) {
        try {
            String path = "/" + encode(bucket) + "/" + encodePath(key);
            URI base = URI.create(endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint);
            URI uri = URI.create(base.toString() + path);
            String payloadHash = sha256(body);
            String timestamp = AMZ_DATE.format(Instant.now());
            String date = SHORT_DATE.format(Instant.now());
            String host = uri.getRawAuthority();
            String canonicalHeaders = "host:" + host + "\n" + "x-amz-content-sha256:" + payloadHash + "\n" + "x-amz-date:" + timestamp + "\n";
            String signedHeaders = "host;x-amz-content-sha256;x-amz-date";
            String canonicalRequest = method + "\n" + uri.getRawPath() + "\n\n" + canonicalHeaders + "\n" + signedHeaders + "\n" + payloadHash;
            String scope = date + "/" + region + "/s3/aws4_request";
            String toSign = "AWS4-HMAC-SHA256\n" + timestamp + "\n" + scope + "\n" + sha256(canonicalRequest.getBytes(StandardCharsets.UTF_8));
            byte[] keyDate = hmac(("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8), date);
            byte[] keyRegion = hmac(keyDate, region);
            byte[] keyService = hmac(keyRegion, "s3");
            byte[] signingKey = hmac(keyService, "aws4_request");
            String signature = HexFormat.of().formatHex(hmac(signingKey, toSign));
            String authorization = "AWS4-HMAC-SHA256 Credential=" + accessKey + "/" + scope + ", SignedHeaders=" + signedHeaders + ", Signature=" + signature;
            HttpRequest.BodyPublisher publisher = method.equals("PUT") ? HttpRequest.BodyPublishers.ofByteArray(body) : HttpRequest.BodyPublishers.noBody();
            HttpRequest request = HttpRequest.newBuilder(uri).header("x-amz-date", timestamp).header("x-amz-content-sha256", payloadHash)
                    .header("Authorization", authorization).header("Content-Type", contentType).method(method, publisher).build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300) throw new ApplicationException("R2 trả về lỗi HTTP " + response.statusCode() + ".");
            return response.body();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ApplicationException("Yêu cầu lưu tệp lên R2 bị gián đoạn.", ex);
        } catch (java.io.IOException | java.security.GeneralSecurityException ex) {
            throw new ApplicationException("Không thể truy cập R2.", ex);
        }
    }

    private void requireConfiguration() {
        if (endpoint == null || endpoint.isBlank() || bucket == null || bucket.isBlank() || accessKey.isBlank() || secretKey.isBlank())
            throw new ApplicationException("Chưa cấu hình đầy đủ thông tin R2.");
    }
    private String sha256(byte[] input) throws java.security.GeneralSecurityException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
    }
    private byte[] hmac(byte[] key, String value) throws java.security.GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }
    private String encodePath(String value) {
        return java.util.Arrays.stream(value.split("/", -1)).map(this::encode).collect(java.util.stream.Collectors.joining("/"));
    }
    private String encode(String value) { return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20").replace("%7E", "~"); }
}
