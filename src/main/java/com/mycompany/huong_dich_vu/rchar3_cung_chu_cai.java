/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.*;
import java.net.http.*;
import org.json.*;

public class rchar3_cung_chu_cai {
    static String sapxep(String str){
        List<Character> cs = new ArrayList<>();
        for(int i = 0; i < str.length(); i++){
            cs.add(str.charAt(i));
        }
        
        Collections.sort(cs);
        
        StringBuilder sb = new StringBuilder();
        
        for(char x : cs){
            sb.append(x);
        }
        
        return sb.toString();
    }
    
    static String nhom(String[] strs){
        TreeMap<String, List<String>> map = new TreeMap<>();
        
        for(int i = 0; i < strs.length; i++){
            String str = strs[i];
            
            String sx = sapxep(str);
            if(!map.containsKey(sx)){
                List<String> val = new ArrayList<>();
                val.add(str);
                map.put(sx, val);
            }else{
                List<String> val = map.get(sx);
                val.add(str);
                map.put(sx, val);
            }
        }
        
        StringBuilder sb = new StringBuilder();
        for(Map.Entry<String, List<String>> x : map.entrySet()){
            List<String> val = x.getValue();
            
            Collections.sort(val);
            for(String y : val){
                sb.append(y).append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            sb.append("|");
        }
        
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/character";
        String msv = "B21DCDT104";
        String qcode = "pz7Lgmns";
        
        HttpClient client = HttpClient.newHttpClient();
        
        // a. Gửi GET /api/rest/character?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getURL = url + "?studentCode=B21DCDT104&qCode=pz7Lgmns";
        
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
        
        // b. Server trả về `data` là object gồm `words`.
        JSONArray words = data.getJSONArray("words");
        
        String[] strs = new String[words.length()];
        for(int i = 0; i < strs.length; i++){
            strs[i] = words.getString(i);
        }
        
        // c. Nhóm các từ cùng chữ cái sau khi sắp xếp, rồi sắp xếp từng nhóm theo thứ tự từ điển.
        // Ví dụ: nếu `words=["eat","tea","tan","ate"]` thì `answer` là `ate,eat,tea|tan`.
        String ans = nhom(strs);
        
        // d. Gửi POST /api/rest/character/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject POSTBody = new JSONObject();
        POSTBody.put("studentCode", msv);
        POSTBody.put("qCode", qcode);
        POSTBody.put("requestId", requestId);
        POSTBody.put("answer", ans);
        
        String postBody = POSTBody.toString();
        
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-type", "application/json")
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

* words

c. Nhom cac tu co cung tap chu cai sau khi sap xep ky tu (anagram), sau do sap xep cac tu trong tung nhom theo thu tu tu dien.

d. Gui POST /api/rest/character/submit voi body JSON gom:

* studentCode
* qCode
* requestId
* answer

e. Vi du:

Neu words = ["eat","tea","tan","ate"]

Thi answer = "ate,eat,tea|tan".
 */
