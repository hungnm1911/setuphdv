/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;
// REST_DATA_wvTH7tKT

import java.net.*;
import java.net.http.*;
import org.json.*;

public class rd5_tong_so_nguyen {
    public static void main(String[] args) throws Exception {
        String examIp = "36.50.135.242";
        String studentCode = "B21DCDT104";
        String qCode = "wvTH7tKT";

        // Bước 0 : Tạo client dùng cho cả bài
        HttpClient client = HttpClient.newHttpClient();

        // Bước 1: GET
        String getUrl = "http://" + examIp + ":2230/api/rest/data"
                + "?studentCode=" + studentCode
                + "&qCode=" + qCode;

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(URI.create(getUrl))
                .GET()
                .build();

        HttpResponse<String> getResponse = client.send(
                getRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        // Bước 2: Parse JSON
        JSONObject obj = new JSONObject(getResponse.body());

        String requestId = obj.getString("requestId");
        JSONArray data = obj.getJSONArray("data");

        // Bước 3: Tính tổng
        int sum = 0;

        for (int i = 0; i < data.length(); i++) {
            sum += data.getInt(i);
        }

        // Bước 4: Tạo body JSON để POST
        JSONObject body = new JSONObject();
        body.put("studentCode", studentCode);
        body.put("qCode", qCode);
        body.put("requestId", requestId);
        body.put("answer", sum);

        // Bước 5: POST
        String postUrl = "http://" + examIp + ":2230/api/rest/data/submit";

        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(postUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> postResponse = client.send(
                postRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        // Bước 6: In kết quả
        System.out.println(postResponse.body());
    }
}
/*
Mot dich vu REST DataService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/data de xu ly cac bai toan voi du lieu nguyen thuy qua HTTP/JSON.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi DataService va thuc hien cac cong viec sau.

a. Gui yeu cau GET /api/rest/data?studentCode=<ma_sinh_vien>&qCode=<qAlias> toi server REST tren cong 2230. Tham so qCode la alias duoc he thong giao, khong dung ma chuan cua cau hoi.

b. Server tra ve JSON gom requestId va data la mot mang so nguyen.

c. Tinh tong tat ca so nguyen trong mang data.

d. Gui POST /api/rest/data/submit voi body JSON chua studentCode, qCode, requestId va answer la tong vua tinh.

e. Vi du: neu data la [1,2,3,4] thi answer la 10.
 */