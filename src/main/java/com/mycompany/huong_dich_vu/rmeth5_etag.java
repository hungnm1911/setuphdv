package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import org.json.*;

public class rmeth5_etag {

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/method";
        String msv = "B21DCDT104";
        String qcode = "YRqBTWnE";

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

        // b. Lấy data và etag
        JSONObject data = body.getJSONObject("data");

        String ticketId = data.getString("ticketId");
        String status = data.getString("status");
        String targetStatus = data.getString("targetStatus");
        int version = data.getInt("version");
        String etag = data.getString("etag");

        // d. Body JSON chứa studentCode, qCode và answer.status = RESOLVED
        JSONObject answer = new JSONObject();
        answer.put("status", "RESOLVED");

        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", msv);
        submitBody.put("qCode", qcode);
        submitBody.put("answer", answer);

        // c. PATCH /api/rest/method/{requestId} kèm header If-Match = etag
        HttpRequest patchReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + requestId))
                .header("Content-Type", "application/json")
                .header("If-Match", etag)
                .method("PATCH", HttpRequest.BodyPublishers.ofString(submitBody.toString()))
                .build();

        HttpResponse<String> patchRes = client.send(
                patchReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("PATCH submit status = " + patchRes.statusCode());
        System.out.println("PATCH submit body = " + patchRes.body());
    }
}

/*
Mot dich vu REST MethodService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de kiem tra cach su dung HTTP method trong quy trinh submit.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi MethodService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan ticket can xu ly. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data gom ticketId, status, targetStatus, version, etag.

c. Gui phase 2 bang phuong thuc PATCH toi /api/rest/method/{requestId} va kem header If-Match dung bang etag nhan duoc.

d. Body JSON chua studentCode, qCode va answer; trong do answer.status bang RESOLVED.

e. Thieu header If-Match, sai etag, hoac dung sai phuong thuc se khong dat.
 */