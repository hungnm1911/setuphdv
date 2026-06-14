/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

// REST_METHOD_gUVFrNmy
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

public class rmeth2_phase2 {
    public static void main(String[] args) throws Exception {
        String examIp = "36.50.135.242";
        String studentCode = "B21DCDT104";
        String qCode = "gUVFrNmy";

        HttpClient client = HttpClient.newHttpClient();

        // Bước 1: GET dữ liệu
        String getUrl = "http://" + examIp + ":2230/api/rest/method"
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

        // Parse JSON response từ GET
        JSONObject getObj = new JSONObject(getResponse.body());

        String requestId = getObj.getString("requestId");

        // Bước 2: Tạo body JSON để PUT
        JSONObject answer = new JSONObject();
        answer.put("status", "done");

        JSONObject body = new JSONObject();
        body.put("studentCode", studentCode);
        body.put("qCode", qCode);
        body.put("answer", answer);

        // Bước 3: PUT cập nhật dữ liệu
        String putUrl = "http://" + examIp + ":2230/api/rest/method/" + requestId;

        HttpRequest putRequest = HttpRequest.newBuilder()
                .uri(URI.create(putUrl))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> putResponse = client.send(
                putRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        // Bước 4: In kết quả server trả về
        System.out.println(putResponse.body());
    }
}
/*
Mot dich vu REST MethodService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de kiem tra cach su dung HTTP method trong quy trinh submit.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi MethodService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan task can cap nhat. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data gom id, title, status.

c. Gui phase 2 bang dung phuong thuc PUT toi /api/rest/method/{requestId}.

d. Body JSON chua studentCode, qCode va answer co status bang done.

e. Dung phuong thuc khac nhu PATCH khong duoc chap nhan cho bai nay.
 */