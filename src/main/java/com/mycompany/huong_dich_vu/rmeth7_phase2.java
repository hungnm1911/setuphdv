package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import org.json.*;

public class rmeth7_phase2 {
    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/method";
        String msv = "B21DCDT104";
        String qcode = "Ty9wKNl1";

        HttpClient client = HttpClient.newHttpClient();

        // a. GET phase 1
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

        // b. data có accountId, currentStatus, riskLevel, requiresAudit
        // Bài này không cần xử lý data, chỉ cần submit answer cố định.

        // d. Tạo answer
        JSONObject answer = new JSONObject();
        answer.put("status", "ACTIVE");
        answer.put("activatedBy", msv.toUpperCase());

        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", msv);
        submitBody.put("qCode", qcode);
        submitBody.put("answer", answer);

        // c. PUT /api/rest/method/{requestId}
        HttpRequest putReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + requestId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(submitBody.toString()))
                .build();

        HttpResponse<String> putRes = client.send(
                putReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("PUT submit status = " + putRes.statusCode());
        System.out.println("PUT submit body = " + putRes.body());
    }
}

/*
Mot dich vu REST MethodService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de kiem tra cach su dung HTTP method trong quy trinh submit.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi MethodService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan du lieu kich hoat tai khoan. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data gom accountId, currentStatus, riskLevel, requiresAudit.

c. Gui phase 2 bang dung phuong thuc PUT toi /api/rest/method/{requestId}.

d. Body JSON chua studentCode, qCode va answer; trong do answer.status bang ACTIVE va answer.activatedBy bang ma sinh vien da gui, viet hoa.

e. Dung phuong thuc khac nhu PATCH khong duoc chap nhan cho bai nay.
 */