package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import org.json.*;

public class rhead1_x_checksum {

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/header";
        String msv = "B21DCDT104";
        String qcode = "d22YE7NH";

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

        // b. Parse requestId từ body
        JSONObject body = new JSONObject(getBody);
        String requestId = body.getString("requestId");

        // data là danh sách mã giao dịch, bài này không cần xử lý
        JSONArray data = body.getJSONArray("data");

        // c. Đọc header X-Checksum từ response phase 1
        String checksum = getRes.headers()
                .firstValue("X-Checksum")
                .orElse("");

        System.out.println("X-Checksum = " + checksum);

        // d. Tạo body JSON submit
        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", msv);
        submitBody.put("qCode", qcode);
        submitBody.put("requestId", requestId);

        // e. POST /api/rest/header/submit kèm lại X-Checksum
        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .header("X-Checksum", checksum)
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

b. Server tra ve requestId, data la danh sach ma giao dich va response header X-Checksum.

c. Doc gia tri X-Checksum tu response phase 1.

d. Gui POST /api/rest/header/submit voi body chua studentCode, qCode, requestId va kem lai header X-Checksum.

e. Gia tri header o phase 2 phai trung chinh xac voi header server da tra ve.
 */