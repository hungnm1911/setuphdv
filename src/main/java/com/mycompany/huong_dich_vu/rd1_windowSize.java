/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.net.*;
import java.net.http.*;
import org.json.*;
import java.util.*;

public class rd1_windowSize {
    static String trungVi(int[] vals, int k){
        StringBuilder sb = new StringBuilder();
        int len = vals.length - k;
        
        for(int i = 0; i <= len; i++){
            List<Integer> list = new ArrayList<>();
            for(int j = i; j < i + k; j++){
                list.add(vals[j]);
            }
            
            Collections.sort(list);
            double tv;
            
            // 1 2 3 4
            // 0 1 2 3
            
            if(k % 2 == 1){
                tv = list.get(k / 2);
            }else{
                int trai = list.get(k / 2);
                int phai = list.get((k / 2) - 1);
                
                tv = (trai + phai) / 2.0;
            }
            
            String res = String.format(Locale.US, "%.2f", tv);
            sb.append(res).append(",");
        }
        sb.deleteCharAt(sb.length() - 1); 
        
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception{
        String url = "http://36.50.135.242:2230/api/rest/data";
        String qcode = "fPtMXLXx";
        String msv = "B21DCDT104";
        
        HttpClient client = HttpClient.newHttpClient();
        
        // a. Gửi GET /api/rest/data?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getURL = url + "?"
                + "studentCode=" + msv
                +"&"
                +"qCode=" + qcode;
        
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(getURL))
                .GET()
                .build();
        
        HttpResponse<String> getRes = client.send(
                getReq, 
                HttpResponse.BodyHandlers.ofString());
        
        // b. Server trả về `data` là object gồm `values` (mảng số nguyên) và `windowSize`.
        String resBody = getRes.body();
        
        JSONObject body = new JSONObject(resBody);
        
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");
        
        JSONArray values = data.getJSONArray("values");
        int windowSize = data.getInt("windowSize");
        
        int[] vals = new int[values.length()];
        
        for(int i = 0; i < vals.length; i++){
            vals[i] = values.getInt(i);
        }
        
        // c. Tính trung vị của từng cửa sổ trượt kích thước `windowSize` theo thứ tự xuất hiện. 
        String ans = trungVi(vals, windowSize);
        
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
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/data de xu ly cac bai toan voi du lieu dang mang, chuoi ma va so lieu.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/data?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve data la object gom:

* values (mang so nguyen)
* windowSize

c. Tinh trung vi (median) cua tung cua so truot co kich thuoc windowSize theo dung thu tu xuat hien.

d. Gui POST /api/rest/data/submit voi body JSON gom:

* studentCode
* qCode
* requestId
* answer

e. Vi du:

Neu values = [1,2,3,4] va windowSize = 2

Cac cua so truot la:

* [1,2] → median = 1.50
* [2,3] → median = 2.50
* [3,4] → median = 3.50

Thi answer la:

1.50,2.50,3.50
 */
