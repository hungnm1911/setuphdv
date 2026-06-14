package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;

public class robj5_quote_totalfee {

    static Quote chonQuoteTotNhat(List<Quote> quotes, double weightKg, int maxEtaDays) {
        Quote best = null;

        for (Quote q : quotes) {
            if (q.getEtaDays() <= maxEtaDays) {
                double totalFee = tinhTotalFee(q, weightKg);
                q.setTotalFee(totalFee);

                if (best == null) {
                    best = q;
                } else {
                    if (q.getTotalFee() < best.getTotalFee()) {
                        best = q;
                    } else if (q.getTotalFee() == best.getTotalFee()
                            && q.getReliability() > best.getReliability()) {
                        best = q;
                    }
                }
            }
        }

        return best;
    }

    static double tinhTotalFee(Quote q, double weightKg) {
        double totalFee = q.getBaseFee() + weightKg * q.getPerKgFee();
        return Math.round(totalFee * 100.0) / 100.0;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/object";
        String msv = "B21DCDT104";
        String qcode = "xc1ZtGzG";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET để nhận requestId và data
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=" + msv + "&qCode=" + qcode))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body();

        System.out.println("GET status = " + getRes.statusCode());
        System.out.println("GET body = " + getBody);

        JSONObject body = new JSONObject(getBody);
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Chuẩn hóa data
        String orderId = data.getString("orderId");
        double weightKg = data.getDouble("weightKg");
        int maxEtaDays = data.getInt("maxEtaDays");
        JSONArray qArr = data.getJSONArray("quotes");

        List<Quote> quotes = new ArrayList<>();

        for (int i = 0; i < qArr.length(); i++) {
            JSONObject qObj = qArr.getJSONObject(i);

            String carrier = qObj.getString("carrier");
            double baseFee = qObj.getDouble("baseFee");
            double perKgFee = qObj.getDouble("perKgFee");
            int etaDays = qObj.getInt("etaDays");
            double reliability = qObj.getDouble("reliability");

            quotes.add(new Quote(carrier, baseFee, perKgFee, etaDays, reliability));
        }

        // c, d. Chọn quote hợp lệ có totalFee nhỏ nhất, nếu bằng thì reliability cao hơn
        Quote best = chonQuoteTotNhat(quotes, weightKg, maxEtaDays);

        // e. Gửi POST /api/rest/object/submit
        JSONObject answer = new JSONObject();
        answer.put("carrier", best.getCarrier());
        answer.put("totalFee", best.getTotalFee());
        answer.put("etaDays", best.getEtaDays());

        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", msv);
        submitBody.put("qCode", qcode);
        submitBody.put("requestId", requestId);
        submitBody.put("answer", answer);

        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(submitBody.toString()))
                .build();

        HttpResponse<String> submitRes = client.send(
                submitReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("POST submit status = " + submitRes.statusCode());
        System.out.println("POST submit body = " + submitRes.body());
    }

    static class Quote {
        String carrier;
        double baseFee;
        double perKgFee;
        int etaDays;
        double reliability;
        double totalFee;

        public Quote(String carrier, double baseFee, double perKgFee, int etaDays, double reliability) {
            this.carrier = carrier;
            this.baseFee = baseFee;
            this.perKgFee = perKgFee;
            this.etaDays = etaDays;
            this.reliability = reliability;
        }

        public String getCarrier() {
            return carrier;
        }

        public double getBaseFee() {
            return baseFee;
        }

        public double getPerKgFee() {
            return perKgFee;
        }

        public int getEtaDays() {
            return etaDays;
        }

        public double getReliability() {
            return reliability;
        }

        public double getTotalFee() {
            return totalFee;
        }

        public void setTotalFee(double totalFee) {
            this.totalFee = totalFee;
        }
    }
}

/*
Mot dich vu REST ObjectService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/object de xu ly cac bai toan voi doi tuong JSON.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi ObjectService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/object?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data gom orderId, weightKg, maxEtaDays, quotes. Moi quote co carrier, baseFee, perKgFee, etaDays, reliability.

c. Chi xet quote co etaDays <= maxEtaDays. Tinh totalFee = baseFee + weightKg * perKgFee va lam tron 2 chu so thap phan.

d. Chon quote co totalFee nho nhat; neu bang nhau, chon quote co reliability cao hon.

e. Gui POST /api/rest/object/submit voi body JSON chua studentCode, qCode, requestId va answer gom carrier, totalFee, etaDays.
 */