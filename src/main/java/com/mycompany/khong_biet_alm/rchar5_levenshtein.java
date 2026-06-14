package com.mycompany.khong_biet_alm;

import java.net.*;
import java.net.http.*;
import org.json.*;

public class rchar5_levenshtein {

    static int levenshtein(String source, String target) {
        int n = source.length();
        int m = target.length();

        int[][] dp = new int[n + 1][m + 1];

        // source rỗng -> cần thêm j ký tự để thành target
        for (int j = 0; j <= m; j++) {
            dp[0][j] = j;
        }

        // target rỗng -> cần xóa i ký tự từ source
        for (int i = 0; i <= n; i++) {
            dp[i][0] = i;
        }

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {

                if (source.charAt(i - 1) == target.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    int xoa = dp[i - 1][j];
                    int them = dp[i][j - 1];
                    int thayThe = dp[i - 1][j - 1];

                    dp[i][j] = 1 + Math.min(xoa, Math.min(them, thayThe));
                }
            }
        }

        return dp[n][m];
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/character";
        String msv = "B21DCDT104";
        String qcode = "WpzvGNaK";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/character?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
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
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `source` và `target`.
        String source = data.getString("source");
        String target = data.getString("target");

        // c. Tính Levenshtein distance giữa hai chuỗi.
        // Ví dụ: nếu `source="kitten"` và `target="sitting"` thì `answer` là `3`.
        int answer = levenshtein(source, target);

        System.out.println("source = " + source);
        System.out.println("target = " + target);
        System.out.println("answer = " + answer);

        // d. Gửi POST /api/rest/character/submit với body JSON gồm studentCode, qCode, requestId và answer.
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

        System.out.println("POST status = " + postRes.statusCode());
        System.out.println("POST body = " + postRes.body());
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/character de xu ly cac bai toan ve chuoi va ky tu. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/character?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `source` va `target`.

c. Tinh Levenshtein distance giua hai chuoi.

d. Gui POST /api/rest/character/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu `source="kitten"` va `target="sitting"` thi `answer` la `3`.
 */