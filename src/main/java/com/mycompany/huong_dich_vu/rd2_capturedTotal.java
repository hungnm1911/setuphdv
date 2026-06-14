package com.mycompany.huong_dich_vu;

import java.net.*;
import java.net.http.*;
import java.util.*;

import org.json.*;

public class rd2_capturedTotal {
    static JSONObject tinhTien(List<Trans> gds){
        double capturedTotal = 0;
        double refundedTotal = 0;
        int failedCount = 0;

        for(Trans gd : gds){
            String status = gd.getStatus();
            Double amount = gd.getAmount();

            if(status.equals("CAPTURED")){
                capturedTotal += amount;
            }

            if(status.equals("REFUNDED")){
                refundedTotal += amount;
            }

            if (status.equals("FAILED")){
                failedCount++;
            }
        }

        double netTotal = capturedTotal - refundedTotal;

        JSONObject res = new JSONObject();
        res.put("capturedTotal", capturedTotal);
        res.put("refundedTotal", refundedTotal);
        res.put("netTotal", netTotal);
        res.put("failedCount", failedCount);

        return res;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/data";
        String msv = "B21DCDT104";
        String qcode = "LIhsW7Fl";

        HttpClient client = HttpClient.newHttpClient();
        //a.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=LIhsW7Fl"))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body();
        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONArray data = body.getJSONArray("data");

        // b.
        List<Trans> gds = new ArrayList<>();
        for(int i = 0; i < data.length(); i++){
            JSONObject t = data.getJSONObject(i);

            double amount = t.getDouble("amount");
            String currency = t.getString("currency");
            String transactionId = t.getString("transactionId");
            String status = t.getString("status");

            gds.add(new Trans(amount, currency, transactionId, status));
        }

        // c.
        JSONObject ans = tinhTien(gds);

        // d.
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

        System.out.println(postRes);
    }

    static class Trans {
        double amount;
        String currency;
        String transactionId;
        String status;

        public Trans(double amount, String currency, String transactionId, String status) {
            this.amount = amount;
            this.currency = currency;
            this.transactionId = transactionId;
            this.status = status;
        }

        public double getAmount() {
            return amount;
        }

        public String getCurrency() {
            return currency;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public String getStatus() {
            return status;
        }
    }
}
/*
Mot dich vu REST DataService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/data de xu ly cac bai toan voi du lieu nguyen thuy qua HTTP/JSON.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi DataService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/data?studentCode=<ma_sinh_vien>&qCode=<qAlias>. Tham so qCode la alias runtime duoc giao trong he thong.

b. Server tra ve requestId va data la mang giao dich, moi giao dich gom:

* transactionId
* amount
* currency
* status

c. Tinh:

* capturedTotal: tong so tien cua cac giao dich co status = CAPTURED
* refundedTotal: tong so tien cua cac giao dich co status = REFUNDED
* netTotal = capturedTotal - refundedTotal
* failedCount: so luong giao dich co status = FAILED

Cac gia tri tien duoc lam tron den 2 chu so thap phan.

d. Gui POST /api/rest/data/submit voi body JSON chua:

* studentCode
* qCode
* requestId
* answer

Trong do answer la mot object gom:

* capturedTotal
* refundedTotal
* netTotal
* failedCount

e. Vi du answer hop le:

{"capturedTotal":120.50,"refundedTotal":20.00,"netTotal":100.50,"failedCount":1}
*/
