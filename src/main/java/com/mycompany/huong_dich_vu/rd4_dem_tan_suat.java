/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import java.util.*;
import org.json.*;

public class rd4_dem_tan_suat {
    static String topK(String[] codes, int k){
        List<String> list = new ArrayList<>();
        
        for(String x : codes){
            list.add(x);
        }
        
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        
        for(String x : list){
            if(!map.containsKey(x)){
                map.put(x, 1);
            }else{
                map.put(x, map.get(x) + 1);
            }
        }
        
        List<Map.Entry<String, Integer>> list2 = new ArrayList<>(map.entrySet());
        
        // Tần suất giảm
        // Hòa : Lấy mã nhỏ hơn
        Collections.sort(list2, new Comparator<Map.Entry<String, Integer>>(){
            @Override
            public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
                int compareVal = o2.getValue().compareTo(o1.getValue());
                
                if(compareVal != 0){
                    return compareVal;
                }else{
                    return o1.getKey().compareTo(o2.getKey());
                }
            }
        });
        
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < k; i++){
            Map.Entry<String, Integer> x = list2.get(i);
            
            sb.append(x.getKey())
                    .append("=")
                    .append(x.getValue())
                    .append("|");
        }
        
        sb.deleteCharAt(sb.length() - 1);
        
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception{
        String url = "http://36.50.135.242:2230/api/rest/data";
        String msv = "B21DCDT104";
        String qcode = "ub7uKltg";
        
        HttpClient client = HttpClient.newHttpClient();
        
        // a. Gửi GET /api/rest/data?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getURL = url + "?studentCode=B21DCDT104&qCode=ub7uKltg";
        
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(getURL))
                .GET()
                .build();
        
        HttpResponse<String> getRes = client.send(
                getReq, 
                HttpResponse.BodyHandlers.ofString());
        
        String getBody = getRes.body();
        JSONObject body = new JSONObject(getBody);
        
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");
        
        // b. Server trả về `data` là object gồm `codes` (mảng mã giao dịch) và `k`.
        JSONArray codes = data.getJSONArray("codes");
        int k = data.getInt("k");
        
        String[] mang = new String[codes.length()];
        for(int i = 0; i < mang.length; i++){
            mang[i] = codes.getString(i);
        }
        
        // c. Đếm tần suất từng mã, chọn `k` mã có tần suất cao nhất; nếu hòa thì chọn mã nhỏ hơn theo thứ tự từ điển.
        String ans = topK(mang, k);
        
        // d. Gửi POST /api/rest/data/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject POSTBody = new JSONObject();
        POSTBody.put("studentCode", msv);
        POSTBody.put("qCode", qcode);
        POSTBody.put("requestId", requestId);
        POSTBody.put("answer", ans);
        
        String postBody = POSTBody.toString();
        
        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build();
        
        HttpResponse postRes = client.send(
                postReq, 
                HttpResponse.BodyHandlers.ofString());
    }
}
/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/data de xu ly cac bai toan voi du lieu dang mang, chuoi ma va so lieu. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/data?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `codes` (mang ma giao dich) va `k`.

c. Dem tan suat tung ma, chon `k` ma co tan suat cao nhat; neu hoa thi chon ma nho hon theo thu tu tu dien.

d. Gui POST /api/rest/data/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu `codes=["TX-10","TX-20","TX-10"]` va `k=1` thi `answer` la `TX-10=2`.
 */