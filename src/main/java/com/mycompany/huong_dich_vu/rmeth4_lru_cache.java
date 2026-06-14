/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import java.util.*;
import org.json.*;

/**
 *
 * @author manhung
 */
public class rmeth4_lru_cache {
    static String loaiKey(JSONArray requests){
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        
        for(int i = 0; i < requests.length(); i++){
            JSONObject request = requests.getJSONObject(i);
            
            String id = request.getString("id");
            String key = request.getString("key");
            
            if(!map.containsKey(key)){
                map.put(key, id);
            }
        }
        
        StringBuilder sb = new StringBuilder();
        for(Map.Entry<String, String> x : map.entrySet()){
            sb.append(x.getValue()).append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception{
        String url = "http://36.50.135.242:2230/api/rest/method";
        String msv = "B21DCDT104";
        String qcode = "WNOXYJOv";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/object?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=WNOXYJOv"))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(getReq, HttpResponse.BodyHandlers.ofString());

        String getBody = getRes.body();
        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");
        
        // b. Server trả về `data` là object gồm `capacity` và `requests`.
        int capacity = data.getInt("capacity");
        JSONArray requests = data.getJSONArray("requests");
        
        // c. Duyệt các request theo thứ tự, chỉ nhận request đầu tiên của mỗi key và loại bỏ duplicate theo LRU cache.
        // Ví dụ: nếu chỉ nhận được `REQ-101,REQ-205` thì `answer` là `REQ-101,REQ-205`.
        String ans = loaiKey(requests);
        
        // d. Gửi PUT /api/rest/method/{requestId} với body JSON gồm studentCode, qCode và answer.
        JSONObject postBody = new JSONObject();
        postBody.put("studentCode", msv);
        postBody.put("qCode", qcode);
        postBody.put("answer", ans);
        
        HttpRequest putReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + requestId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(postBody.toString()))
                .build();
        
        HttpResponse putRes = client.send(putReq, HttpResponse.BodyHandlers.ofString());
    }
}
/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de xu ly cac bai toan mo phong phuong thuc xu ly, trang thai va quan he phu thuoc.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `capacity` va `requests`.

c. Duyet cac request theo thu tu, chi nhan request dau tien cua moi key va loai bo duplicate theo LRU cache.

d. Gui PUT /api/rest/method/{requestId} voi body JSON gom studentCode, qCode va answer.

Luu y: requestId lay tu phase 1 va truyen tren path.

e. Vi du: neu chi nhan duoc `REQ-101,REQ-205` thi `answer` la `REQ-101,REQ-205`.
 */