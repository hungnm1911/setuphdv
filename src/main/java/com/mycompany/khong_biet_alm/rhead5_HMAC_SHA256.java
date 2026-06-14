package com.mycompany.khong_biet_alm;

// REST_HEADER_jasu6dFB

import org.json.*;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class rhead5_HMAC_SHA256 {

    static String tinhHmacSHA256(String payload, String signingKey) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec keySpec = new SecretKeySpec(
                signingKey.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        mac.init(keySpec);

        byte[] hashBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

        StringBuilder hex = new StringBuilder();

        for (byte b : hashBytes) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }

    static String taoPayload(String nonce, JSONArray events, String studentCode) {
        StringBuilder sb = new StringBuilder();

        sb.append(nonce);
        sb.append(":");

        for (int i = 0; i < events.length(); i++) {
            sb.append(events.getString(i));

            if (i < events.length() - 1) {
                sb.append("|");
            }
        }

        sb.append(":");
        sb.append(studentCode.toUpperCase());

        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/header";
        String msv = "B21DCDT104";
        String qcode = "jasu6dFB";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/header?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=" + msv + "&qCode=" + qcode))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body();
        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `nonce`, `signingKey` và `events`.
        String nonce = data.getString("nonce");
        String signingKey = data.getString("signingKey");
        JSONArray events = data.getJSONArray("events");

        // c. Tạo payload `nonce:event1|event2|...:STUDENT_CODE_UPPER` rồi tính HMAC-SHA256.
        // Ví dụ: nếu chữ ký hex là `9f0a...` thì `answer` là chuỗi hex đó.
        // Tạo payload theo đề
        String payload = taoPayload(nonce, events, msv);

        // Tính HMAC-SHA256
        String answer = tinhHmacSHA256(payload, signingKey);

        // d. Gửi POST /api/rest/header/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", msv);
        submitBody.put("qCode", qcode);
        submitBody.put("requestId", requestId);
        submitBody.put("answer", answer);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(submitBody.toString()))
                .build();

        HttpResponse<String> postRes = client.send(
                postReq,
                HttpResponse.BodyHandlers.ofString()
        );
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/header de xu ly cac bai toan ma kiem tra, chu ky va bam du lieu. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/header?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `nonce`, `signingKey` va `events`.

c. Tao payload `nonce:event1|event2|...:STUDENT_CODE_UPPER` roi tinh HMAC-SHA256.

d. Gui POST /api/rest/header/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu chu ky hex la `9f0a...` thi `answer` la chuoi hex do.
 */