package com.mycompany.khong_biet_alm;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONArray;
import org.json.JSONObject;

public class rd6_patience_sorting {
    static int lengthOfLIS(JSONArray values) {
        int[] tails = new int[values.length()];
        int size = 0;

        for (int i = 0; i < values.length(); i++) {
            int x = values.getInt(i);

            int left = 0;
            int right = size;

            // tìm vị trí đầu tiên >= x
            while (left < right) {
                int mid = (left + right) / 2;

                if (tails[mid] < x) {
                    left = mid + 1;
                } else {
                    right = mid;
                }
            }

            tails[left] = x;

            if (left == size) {
                size++;
            }
        }

        return size;
    }

    public static void main(String[] args) throws Exception {
        String baseUrl = "http://36.50.135.242:2230/api/rest/data";
        String studentCode = "B21DCDT104";
        String qCode = "KSSgVRjx";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/data?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getUrl = baseUrl + "?studentCode=" + studentCode + "&qCode=" + qCode;

        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(getUrl))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("GET status = " + getRes.statusCode());
        System.out.println("GET body = " + getRes.body());

        JSONObject root = new JSONObject(getRes.body());

        String requestId = root.getString("requestId");

        JSONObject data = root.getJSONObject("data");

        // b. Server trả về `data` là object gồm `values`.
        JSONArray values = data.getJSONArray("values");

        // c. Chuẩn hóa dữ liệu nếu cần rồi tính độ dài dãy con tăng dài nhất bằng patience sorting.
        // Ví dụ: nếu `values=[3,1,2,5,4]` thì `answer` là `3`.
        int answer = lengthOfLIS(values);

        System.out.println("answer = " + answer);

        // d. Gửi POST /api/rest/data/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject postBody = new JSONObject();
        postBody.put("studentCode", studentCode);
        postBody.put("qCode", qCode);
        postBody.put("requestId", requestId);
        postBody.put("answer", answer);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody.toString()))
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
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/data de xu ly cac bai toan voi du lieu dang mang, chuoi ma va so lieu. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/data?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `values`.

c. Chuan hoa du lieu neu can roi tinh do dai day con tang dai nhat bang patience sorting.

d. Gui POST /api/rest/data/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu `values=[3,1,2,5,4]` thi `answer` la `3`.
 */
