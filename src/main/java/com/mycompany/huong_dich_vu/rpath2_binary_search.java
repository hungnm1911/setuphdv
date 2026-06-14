package com.mycompany.huong_dich_vu;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class rpath2_binary_search {
    static String search(List<Record> records, int target) {
        for (Record r : records) {
            if (r.threshold >= target) {
                return r.id;
            }
        }

        return "";
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "C2dwFNYs";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/path?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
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

        System.out.println("GET status = " + getRes.statusCode());
        System.out.println("GET body = " + getBody);

        // b. Server trả về `data` là object gồm `records` và `target`.
        JSONArray rArr = data.getJSONArray("records");
        int target = data.getInt("target");

        // c. Dùng binary search trên danh sách đã sắp xếp để tìm bản ghi đầu tiên có giá trị không nhỏ hơn `target`.
        // Ví dụ: nếu chọn bản ghi `R3` thì `answer` là `R3`.
        List<Record> records = new ArrayList<>();
        for(int i = 0; i < rArr.length(); i++){
            JSONObject record = rArr.getJSONObject(i);
            String id = record.getString("id");
            int threshold = record.getInt("threshold");

            records.add(new Record(id, threshold));
        }

        String ans = search(records, target);

        // d. Gửi POST /api/rest/path/submit với body JSON gồm studentCode, qCode, requestId và answer.
        String submitUrl = url + "/submit"
                + "?studentCode=" + msv
                + "&qCode=" + qcode
                + "&requestId=" + requestId
                + "&answer=" + ans;

        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(submitUrl))
                .GET()
                .build();

        HttpResponse<String> submitRes = client.send(
                submitReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("SUBMIT status = " + submitRes.statusCode());
        System.out.println("SUBMIT body = " + submitRes.body());

        System.out.println("SUBMIT status = " + submitRes.statusCode());
        System.out.println("SUBMIT body = " + submitRes.body());
    }

    static class Record{
        String id;
        int threshold;

        public Record(String id, int threshold) {
            this.id = id;
            this.threshold = threshold;
        }

        public String getId() {
            return id;
        }

        public int getThreshold() {
            return threshold;
        }
    }
}
/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de xu ly cac bai toan lua chon ban ghi va tim duong di. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `records` va `target`.

c. Dung binary search tren danh sach da sap xep de tim ban ghi dau tien co gia tri khong nho hon `target`.

d. Gui POST /api/rest/path/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu chon ban ghi `R3` thi `answer` la `R3`.
 */