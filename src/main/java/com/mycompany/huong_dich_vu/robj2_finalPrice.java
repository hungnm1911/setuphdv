package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import org.json.*;

public class robj2_finalPrice {

    static double tinhFinalPrice(Product p) {
        double finalPrice = p.getPrice()
                * (1 + p.getTaxRate() / 100.0)
                * (1 - p.getDiscount() / 100.0);

        return Math.round(finalPrice * 100.0) / 100.0;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/object";
        String msv = "B21DCDT104";
        String qcode = "jYyVKML8";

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

        // b. Chuẩn hóa JSON product về object Java
        String name = data.getString("name");
        double price = data.getDouble("price");
        double taxRate = data.getDouble("taxRate");
        double discount = data.getDouble("discount");

        Product product = new Product(name, price, taxRate, discount);

        // c. Tính finalPrice
        double finalPrice = tinhFinalPrice(product);

        // d. Gửi POST /api/rest/object/submit
        JSONObject answer = new JSONObject();
        answer.put("finalPrice", finalPrice);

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

    static class Product {
        String name;
        double price;
        double taxRate;
        double discount;

        public Product(String name, double price, double taxRate, double discount) {
            this.name = name;
            this.price = price;
            this.taxRate = taxRate;
            this.discount = discount;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public double getTaxRate() {
            return taxRate;
        }

        public double getDiscount() {
            return discount;
        }
    }
}

/*
Mot dich vu REST ObjectService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/object de xu ly cac bai toan voi doi tuong JSON.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi ObjectService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/object?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime, khong dung ma chuan cua cau hoi.

b. Server tra ve requestId va data la object san pham gom name, price, taxRate, discount.

c. Tinh finalPrice = price * (1 + taxRate / 100) * (1 - discount / 100), lam tron 2 chu so thap phan.

d. Gui POST /api/rest/object/submit voi body JSON chua studentCode, qCode, requestId va answer la object co truong finalPrice.

e. Sai so chap nhan toi da 0.01.

 */