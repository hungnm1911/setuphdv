package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;

// 0 1 2 3 4

public class rhead2_windowSize_rolling_hash {
    static String rollingHash(String text, int windowSize){
        int n = text.length();

        Set<String> set = new HashSet<>();

        for(int i = 0; i <= n - windowSize; i++){
            // cắt chuỗi có độ dài đúng bằng windowSize để xem có trong set chưa
            String sub = text.substring(i, i + windowSize);

            if(set.contains(sub)){
                return sub;
            }

            set.add(sub);
        }

        return "NONE";
    }

    public static void main(String[] args) throws  Exception{
        String url = "http://36.50.135.242:2230/api/rest/header";
        String msv = "B21DCDT104";
        String qcode = "h3gMwtqr";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/header?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=h3gMwtqr"))
                .GET()
                .build();

        HttpResponse getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body().toString();

        JSONObject body = new JSONObject(getBody);
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `text` và `windowSize`.
        String text = data.getString("text");
        int windowSize = data.getInt("windowSize");

        // c. Dò chuỗi con độ dài `windowSize` đầu tiên xuất hiện lặp lại bằng rolling hash.
        // Ví dụ: nếu chuỗi lặp đầu tiên là `abca` thì `answer` là `abca`.
        String ans = rollingHash(text, windowSize);

        // d. Gửi POST /api/rest/header/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject resBody = new JSONObject();
        resBody.put("studentCode", msv);
        resBody.put("qCode", qcode);
        resBody.put("requestId", requestId);
        resBody.put("answer", ans);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "json/application")
                .POST(HttpRequest.BodyPublishers.ofString(resBody.toString()))
                .build();

        HttpResponse postRes = client.send(
                postReq,
                HttpResponse.BodyHandlers.ofString()
        );
    }
}
/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/header de xu ly cac bai toan ma kiem tra, chu ky va bam du lieu.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/header?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `text` va `windowSize`.

c. Do chuoi con do dai `windowSize` dau tien xuat hien lap lai bang rolling hash.

d. Gui POST /api/rest/header/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu chuoi lap dau tien la `abca` thi `answer` la `abca`.
 */