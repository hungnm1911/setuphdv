package com.mycompany.huong_dich_vu;


import java.net.http.*;
import java.net.*;

import org.json.*;

public class rchar4_thay_email {
    static String nhayCam(String data){
        String[] logs = data.split("\\|\\|");
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < logs.length; i++){
            String log = logs[i];

            String[] ps = log.split(" ");
            sb.append(ps[0] + " ");
            for(int j = 1; j < ps.length; j++){
                String p = ps[j];

                if(p.startsWith("user=")){
                    sb.append("user=[EMAIL] ");
                }
                if(p.startsWith("phone=")){
                    sb.append("phone=[PHONE] ");
                }

                if(p.startsWith("token=")){
                    sb.append("token=[TOKEN] ");
                }

                if(p.startsWith("action=")){
                    sb.append(p);
                }
            }

            sb.append("||");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.deleteCharAt(sb.length() - 1);

        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/character";

        String msv = "B21DCDT104";
        String qcode = "S4hBLplr";

        HttpClient client = HttpClient.newHttpClient();

        //a.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=S4hBLplr"))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getbody = getRes.body();
        JSONObject body = new JSONObject(getbody);

        String requestId = body.getString("requestId");
        String data = body.getString("data");

        // b.


        // c.
        String ans = nhayCam(data);

        //d.
        JSONObject postBody = new JSONObject();
        postBody.put("studentCode", msv);
        postBody.put("qCode", qcode);
        postBody.put("requestId", requestId );
        postBody.put("answer", ans);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .POST(HttpRequest.BodyPublishers.ofString(postBody.toString()))
                .build();

        HttpResponse postRes = client.send(
                postReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println(postRes);
    }
}
/*
Mot dich vu REST CharacterService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/character de xu ly cac bai toan ve chuoi va ky tu qua HTTP/JSON.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi CharacterService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/character?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data la nhieu dong log noi voi nhau bang dau ||. Moi dong co the chua:

* Email
* So dien thoai Viet Nam gom 10 chu so, bat dau bang 0
* Token co dang token=<gia_tri>

c. Thay the:

* Email thanh [EMAIL]
* So dien thoai thanh [PHONE]
* Token thanh token=[TOKEN]

Giu nguyen thu tu cac dong.

d. Gui POST /api/rest/character/submit voi body JSON chua:

* studentCode
* qCode
* requestId
* answer

Trong do answer la chuoi log sau khi da che du lieu, cac dong van duoc noi voi nhau bang dau ||.

e. Vi du mot phan ket qua:

INFO user=[EMAIL] phone=[PHONE] token=[TOKEN] .
*/
