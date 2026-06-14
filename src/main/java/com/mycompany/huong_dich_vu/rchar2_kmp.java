/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.net.*;
import java.net.http.*;

import org.json.*;

public class rchar2_kmp {
    static int KMP(String text, String pattern){
        int ans = -1;
        
        for(int i = 0; i < text.length() - pattern.length(); i++){
            if(text.charAt(i) == pattern.charAt(0)){
                boolean check = true;
                
                for(int j = 0; j < pattern.length(); j++){
                    if(text.charAt(i + j) != pattern.charAt(j)){
                        check = false;
                    }
                }
                
                if(check){
                    ans = i;
                    break;
                }
            }
        }
        
        return ans;
    }
    
    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/character";
        
        String msv = "B21DCDT104";
        String qcode = "EzMxkJ3l";
        
        HttpClient client = HttpClient.newHttpClient();
        
        // a. Gửi GET /api/rest/character?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getURL = url + "?studentCode=B21DCDT104&qCode=EzMxkJ3l";
        
        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(URI.create(getURL))
                .GET()
                .build();
        
        HttpResponse<String> getResponse = client.send(
                getRequest, 
                HttpResponse.BodyHandlers.ofString());
        
        String getBody = getResponse.body();
        JSONObject body = new JSONObject(getBody);
        
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");
        
        // b. Server trả về `data` là object gồm `text` và `pattern`.
        String text = data.getString("text");
        String pattern = data.getString("pattern");
        
        // c. Tìm vị trí xuất hiện đầu tiên của `pattern` trong `text` bằng KMP.
        // Ví dụ: nếu `text="alpha beta gamma"` và `pattern="beta"` thì `answer` là `6`.
        int ans = KMP(text, pattern);
        
        // d. Gửi POST /api/rest/character/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject POSTBody = new JSONObject();
        POSTBody.put("studentCode", msv);
        POSTBody.put("qCode", qcode);
        POSTBody.put("requestId", requestId);
        POSTBody.put("answer", ans);
        
        String postBody = POSTBody.toString();
        
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "appication/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build();
        
        HttpResponse postResponse = client.send(
                postRequest, 
                HttpResponse.BodyHandlers.ofString());
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/character de xu ly cac bai toan ve chuoi va ky tu.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/character?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve data la object gom:

* text
* pattern

c. Tim vi tri xuat hien dau tien cua pattern trong text bang thuat toan KMP.

d. Gui POST /api/rest/character/submit voi body JSON gom:

* studentCode
* qCode
* requestId
* answer

e. Vi du:

Neu text = "alpha beta gamma" va pattern = "beta"

Thi answer = "6".

 */