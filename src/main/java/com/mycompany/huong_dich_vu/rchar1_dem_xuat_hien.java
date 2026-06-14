package com.mycompany.huong_dich_vu;

// REST_CHARACTER_CjN15ldW
import java.net.*;
import java.net.http.*;

import org.json.*;

public class rchar1_dem_xuat_hien {
    static int demKhopMau(String text, String pattern){
        int count = 0;
        for(int j = 0; j < text.length(); j++){
            for(int i = 0; i < pattern.length(); i++){
                if(pattern.charAt(i) != text.charAt(j + i)){
                    break;
                }
                if(i == pattern.length() - 1){
                    count++;
                }
            }
        }

        return count;
    }

    static String res(String[] patterns, String text){
        StringBuilder sb = new StringBuilder();

        for(String pattern : patterns){
            sb.append(pattern)
                    .append("=")
                    .append(demKhopMau(text, pattern))
                    .append("|");
        }
        sb.deleteCharAt(sb.length() - 1);

        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/character";

        String msv = "B21DCDT104";
        String qcode = "CjN15ldW";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/character?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getURL = url + "?studentCode=B21DCDT104&qCode=CjN15ldW";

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
        // Ví dụ: nếu `text="ababa"` và `patterns=["aba","ba"]` thì `answer` là `aba=2|ba=2`.
        String text = data.getString("text");
        JSONArray pattArr = data.getJSONArray("patterns");

        System.out.print("text :");
        System.out.println(text);
        System.out.print("patterns :");
        System.out.println(pattArr);

        // c. Đếm số lần xuất hiện của từng mẫu trong `patterns` trong `text` bằng khớp đa mẫu.
        String[] patterns = new String[pattArr.length()];
        for(int i = 0; i < patterns.length; i++){
            String patt = pattArr.getString(i);
            patterns[i] = patt;
        }

        String ans = res(patterns, text);
        System.out.println(ans);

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

b. Server tra ve data la mot object gom:

* text
* patterns

c. Dem so lan xuat hien cua tung mau trong patterns trong text bang phuong phap khop da mau.

d. Gui POST /api/rest/character/submit voi body JSON gom:

* studentCode
* qCode
* requestId
* answer

e. Vi du:

Neu text = "ababa" va patterns = ["aba", "ba"]

Thi answer = "aba=2|ba=2" .
 */
