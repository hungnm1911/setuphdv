package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.*;
import java.net.http.*;
import org.json.*;

public class robj3_knapsack {
    static void khoiTao(int[] a, int n){
        for(int i = 1; i <= n; i++){
            a[i] = 0;
        }
    }

    static boolean sinh(int[] a, int n){
        int i = n;

        while (i >= 1 && a[i] == 1){
            a[i] = 0;
            --i;
        }

        if(i == 0) return false;

        a[i] = 1;
        return true;
    }

    // {"weight":8,"id":"I1","value":34}
    static String knapSack(List<Item> items, int capacity){
        int n = items.size();

        int[] a = new int[n + 1];
        khoiTao(a, n);

        boolean ok = true;
        List<String> bestIds = new ArrayList<>();
        int bestVal = 0;

        while (ok){
            List<String> ids = new ArrayList<>();
            int totalVal = 0;
            int totalWeight = 0;

            for(int i = 1; i <= n; i++){
                if (a[i] == 1){
                    Item item = items.get(i - 1);

                    ids.add(item.getId());
                    totalVal += item.getValue();
                    totalWeight += item.getWeight();
                }
            }

            if(totalWeight <= capacity){
                if(totalVal > bestVal){
                    bestVal = totalVal;
                    bestIds = ids;
                }
            }

            ok = sinh(a, n);
        }

        StringBuilder sb = new StringBuilder();

        for(String x : bestIds){
            sb.append(x).append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append("|");
        sb.append(bestVal);

        return sb.toString();
    }

    public static void main(String[] args) throws Exception{
        // Một dịch vụ REST được triển khai trên server tại URL http://<Exam_IP>:2230/api/rest/object để xử lý các bài toán với đối tượng.
        // Yêu cầu: Viết chương trình tại máy trạm (REST client) để giao tiếp với dịch vụ và thực hiện các công việc sau.
        String url = "http://36.50.135.242:2230/api/rest/object";
        String msv = "B21DCDT104";
        String qcode = "LBPW8RGI";

        HttpClient client = HttpClient.newHttpClient();
        // a. Gửi GET /api/rest/object?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=LBPW8RGI"))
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

        // b. Server trả về `data` là object gồm `capacity` và `items`.
        // {"weight":8,"id":"I1","value":34}
        int capacity = data.getInt("capacity");
        JSONArray itemArray = data.getJSONArray("items");

        // c. Giải bài toán 0/1 knapsack để chọn tập item có tổng giá trị lớn nhất mà không vượt quá `capacity`.
        // Ví dụ: nếu chọn `I2` và `I4` với tổng giá trị `98` thì `answer` là `I2,I4|98`.
        List<Item> items = new ArrayList<>();

        for(int i = 0; i < itemArray.length(); i++){
            JSONObject item = itemArray.getJSONObject(i);

            int weight = item.getInt("weight");
            String id = item.getString("id");
            int value = item.getInt("value");

            Item it = new Item(weight, id, value);
            items.add(it);
        }

        String ans = knapSack(items, capacity);

        // d. Gửi POST /api/rest/object/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject postBody = new JSONObject();

        postBody.put("studentCode", msv);
        postBody.put("qCode", qcode);
        postBody.put("requestId", requestId);
        postBody.put("answer", ans);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "json/application")
                .POST(HttpRequest.BodyPublishers.ofString(postBody.toString()))
                .build();

        HttpResponse postRes = client.send(
                postReq,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    static class Item{
        int weight;
        String id;
        int value;

        public Item(int weight, String id, int value) {
            this.weight = weight;
            this.id = id;
            this.value = value;
        }

        public int getWeight() {
            return weight;
        }

        public void setWeight(int weight) {
            this.weight = weight;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Item{" +
                    "weight=" + weight +
                    ", id='" + id + '\'' +
                    ", value=" + value +
                    '}';
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/object de xu ly cac bai toan voi doi tuong. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/object?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `capacity` va `items`.

c. Giai bai toan 0/1 knapsack de chon tap item co tong gia tri lon nhat ma khong vuot qua `capacity`.

d. Gui POST /api/rest/object/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu chon `I2` va `I4` voi tong gia tri `98` thi `answer` la `I2,I4|98`.

 */
