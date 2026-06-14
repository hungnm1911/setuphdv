package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;
import java.nio.charset.*;

public class rpath1_loc_type {
    static String loc(List<Record> records, int k, String type){
        List<Record> rList = new ArrayList<>();

        for(Record r : records){
            String t = r.getType();
            if(t.equals(type)){
                rList.add(r);
            }
        }

        Collections.sort(rList, new Comparator<Record>() {
            @Override
            public int compare(Record o1, Record o2) {
                int val1 = o1.getValue();
                int val2 = o2.getValue();

                return val2 - val1;
            }
        });

        StringBuilder sb = new StringBuilder();
        Record res = rList.get(k - 1);

        sb.append(res.getId()).append("|").append(res.getValue());

        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "23I2XNUo";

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

        // b. Server trả về `data` là object gồm `records`, `k` và `type`.
        //  Ví dụ: nếu phần tử được chọn là `K5` với giá trị `88` thì `answer` là `K5|88`.
        JSONArray rArr = data.getJSONArray("records");
        int k = data.getInt("k");
        String type = data.getString("type");

        // c. Lọc theo `type`, rồi chọn phần tử thứ k theo giá trị lớn nhất bằng heap.
        List<Record> records = new ArrayList<>();

        for(int i = 0; i < rArr.length(); i++){
            JSONObject record = rArr.getJSONObject(i);

            String id = record.getString("id");
            int value = record.getInt("value");
            String t = record.getString("type");

            records.add(new Record(id, value, t));
        }

        String ans = loc(records, k, type);

        // d. Gửi POST /api/rest/path/submit với body JSON gồm studentCode, qCode, requestId và answer.
        String encodedAns = URLEncoder.encode(ans, StandardCharsets.UTF_8);

        String submitUrl = url + "/submit"
                + "?studentCode=" + msv
                + "&qCode=" + qcode
                + "&requestId=" + requestId
                + "&answer=" + encodedAns;

        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(submitUrl))
                .GET()
                .build();

        HttpResponse<String> submitRes = client.send(
                submitReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("GET submit status = " + submitRes.statusCode());
        System.out.println("GET submit body = " + submitRes.body());
    }

    static class Record {
        String id;
        int value;
        String type;

        public Record(String id, int value, String type) {
            this.id = id;
            this.value = value;
            this.type = type;
        }

        public String getId() {
            return id;
        }

        public int getValue() {
            return value;
        }

        public String getType() {
            return type;
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de xu ly cac bai toan lua chon ban ghi va tim duong di. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `records`, `k` va `type`.

c. Loc theo `type`, roi chon phan tu thu k theo gia tri lon nhat bang heap.

d. Gui POST /api/rest/path/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu phan tu duoc chon la `K5` voi gia tri `88` thi `answer` la `K5|88`.
 */
