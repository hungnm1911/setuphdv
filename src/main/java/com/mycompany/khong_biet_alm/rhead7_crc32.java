package com.mycompany.khong_biet_alm;

import org.json.*;

import java.net.*;
import java.net.http.*;
import java.util.zip.*;
import java.nio.charset.*;

public class rhead7_crc32 {

    static String tinhCRC32(String payload) {
        CRC32 crc32 = new CRC32();

        crc32.update(payload.getBytes(StandardCharsets.UTF_8));

        return Long.toHexString(crc32.getValue()).toLowerCase();
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/header";
        String msv = "B21DCDT104";
        String qcode = "qwHLVlYJ";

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

        // b. Server trả về `data` là object gồm `payload` và một giá trị checksum để đối chiếu.
        String payload = data.getString("payload");

        // c. Tính CRC32 của `payload` và nộp lại kết quả ở dạng hex chữ thường.
        // Ví dụ: nếu CRC32 của `payload` là `1a2b3c4d` thì `answer` là `1a2b3c4d`.
        String answer = tinhCRC32(payload);

        System.out.println("answer = " + answer);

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

        System.out.println(postRes.body());
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/header de xu ly cac bai toan ma kiem tra, chu ky va bam du lieu. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/header?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `payload` va mot gia tri checksum de doi chieu.

c. Tinh CRC32 cua `payload` va nop lai ket qua o dang hex chu thuong.

d. Gui POST /api/rest/header/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu CRC32 cua `payload` la `1a2b3c4d` thi `answer` la `1a2b3c4d`.
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/header de xu ly cac bai toan ma kiem tra, chu ky va bam du lieu. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/header?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `payload` va mot gia tri checksum de doi chieu.

c. Tinh CRC32 cua `payload` va nop lai ket qua o dang hex chu thuong.

d. Gui POST /api/rest/header/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu CRC32 cua `payload` la `1a2b3c4d` thi `answer` la `1a2b3c4d`.
 */