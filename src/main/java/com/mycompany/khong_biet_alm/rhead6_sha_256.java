package com.mycompany.khong_biet_alm;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

// REST_HEADER_NnGe47YE
public class rhead6_sha_256 {

    static byte[] sha256(byte[] input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return digest.digest(input);
    }

    static byte[] sha256String(String s) throws Exception {
        return sha256(s.getBytes(StandardCharsets.UTF_8));
    }

    static byte[] concat(byte[] left, byte[] right) {
        byte[] res = new byte[left.length + right.length];

        for (int i = 0; i < left.length; i++) {
            res[i] = left[i];
        }

        for (int i = 0; i < right.length; i++) {
            res[left.length + i] = right[i];
        }

        return res;
    }

    static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }

    static String merkleRoot(JSONArray leaves) throws Exception {
        List<byte[]> level = new ArrayList<>();

        for (int i = 0; i < leaves.length(); i++) {
            String leaf = leaves.getString(i);
            level.add(sha256String(leaf));
        }

        if (level.isEmpty()) {
            return "NONE";
        }

        while (level.size() > 1) {
            List<byte[]> nextLevel = new ArrayList<>();

            for (int i = 0; i < level.size(); i += 2) {
                byte[] left = level.get(i);

                byte[] right;
                if (i + 1 < level.size()) {
                    right = level.get(i + 1);
                } else {
                    right = left;
                }

                byte[] parentInput = concat(left, right);
                byte[] parentHash = sha256(parentInput);

                nextLevel.add(parentHash);
            }

            level = nextLevel;
        }

        return toHex(level.get(0));
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/header";
        String msv = "B21DCDT104";
        String qcode = "NnGe47YE";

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

        // b. Server trả về `data` là object gồm `leaves`.
        JSONArray leaves = data.getJSONArray("leaves");

        // c. Băm từng lá bằng SHA-256 rồi ghép cặp lên dần để lấy Merkle root.
        String ans = merkleRoot(leaves);

        // d. Gửi POST /api/rest/header/submit với body JSON gồm studentCode, qCode, requestId và answer.
        // Ví dụ: nếu root hex là `abcd1234...` thì `answer` là chuỗi hex đó.
        JSONObject resBody = new JSONObject();
        resBody.put("studentCode", msv);
        resBody.put("qCode", qcode);
        resBody.put("requestId", requestId);
        resBody.put("answer", ans);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(resBody.toString()))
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

b. Server tra ve `data` la object gom `leaves`.

c. Bam tung la bang SHA-256 roi ghep cap len dan de lay Merkle root.

d. Gui POST /api/rest/header/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu root hex la `abcd1234...` thi `answer` la chuoi hex do.

(Cac quy tac thuc te

Moi leaf la chuoi UTF-8, bam SHA-256 ra 32 byte.

Len tang tren bang cach ghep cap trai-phai theo thu tu hien co.

Neu tang co so node le, node cuoi duoc nhan doi (right = left).

Parent hash = SHA-256(left_bytes + right_bytes), tuc noi byte hash tho, khong phai noi chuoi hex.

Ket qua answer la chuoi hex chu thuong.
)
 */
