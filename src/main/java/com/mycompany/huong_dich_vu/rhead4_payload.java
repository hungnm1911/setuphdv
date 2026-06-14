package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.json.*;

public class rhead4_payload {

    static String taoPayload(String nonce, List<String> events, String studentCode) {
        String joinedEvents = String.join("|", events);
        return nonce + ":" + joinedEvents + ":" + studentCode.toUpperCase();
    }

    static String hmacSha256(String payload, String signingKey) throws Exception {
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

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/header";
        String msv = "B21DCDT104";
        String qcode = "LR150raD";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET phase 1
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=" + msv + "&qCode=" + qcode))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body();

        System.out.println("GET status = " + getRes.statusCode());
        System.out.println("GET body = " + getBody);

        JSONObject body = new JSONObject(getBody);
        String requestId = body.getString("requestId");

        // b. Server trả về data gồm nonce, events, signingKey
        JSONObject data = body.getJSONObject("data");

        String nonce = data.getString("nonce");
        String signingKey = data.getString("signingKey");

        JSONArray eArr = data.getJSONArray("events");
        List<String> events = new ArrayList<>();

        for (int i = 0; i < eArr.length(); i++) {
            events.add(eArr.getString(i));
        }

        // c. Tạo payload và tính HMAC-SHA256
        String payload = taoPayload(nonce, events, msv);
        String signature = hmacSha256(payload, signingKey);

        System.out.println("payload = " + payload);
        System.out.println("X-Signature = " + signature);

        // d. Body JSON chỉ chứa studentCode, qCode, requestId
        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", msv);
        submitBody.put("qCode", qcode);
        submitBody.put("requestId", requestId);

        // e. POST /api/rest/header/submit kèm header X-Signature
        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .header("X-Signature", signature)
                .POST(HttpRequest.BodyPublishers.ofString(submitBody.toString()))
                .build();

        HttpResponse<String> submitRes = client.send(
                submitReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("POST submit status = " + submitRes.statusCode());
        System.out.println("POST submit body = " + submitRes.body());
    }
}
/*
Mot dich vu REST HeaderService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/header de kiem tra cach doc va gui HTTP header.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi HeaderService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/header?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data gom nonce, events, signingKey.

c. Tao payload theo dung dang nonce:event1|event2|...:STUDENT_CODE_UPPER, sau do tinh HMAC-SHA256 bang signingKey.

d. Gui POST /api/rest/header/submit voi body JSON chua studentCode, qCode, requestId va header X-Signature la chu ky hex vua tinh.

e. Khong dua chu ky vao body neu de yeu cau header; server cham gia tri tu X-Signature.
 */