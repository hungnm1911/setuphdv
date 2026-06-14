package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;

public class rpath6_phase1 {

    static Product chonProduct(List<Product> products) {
        return products.get(0);
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "gSSM3qKS";

        HttpClient client = HttpClient.newHttpClient();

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
        JSONArray data = body.getJSONArray("data");

        List<Product> products = new ArrayList<>();

        for (int i = 0; i < data.length(); i++) {
            JSONObject obj = data.getJSONObject(i);

            int id = obj.getInt("id");
            String name = obj.getString("name");
            int priceVND = obj.getInt("priceVND");

            products.add(new Product(id, name, priceVND));
        }

        Product selected = chonProduct(products);
        int productId = selected.getId();

        String detailUrl = url + "/" + productId
                + "?studentCode=" + msv
                + "&qCode=" + qcode
                + "&requestId=" + requestId
                + "&currency=USD";

        HttpRequest detailReq = HttpRequest.newBuilder()
                .uri(URI.create(detailUrl))
                .GET()
                .build();

        HttpResponse<String> detailRes = client.send(
                detailReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("GET detail status = " + detailRes.statusCode());
        System.out.println("GET detail body = " + detailRes.body());
    }

    static class Product {
        int id;
        String name;
        int priceVND;

        public Product(int id, String name, int priceVND) {
            this.id = id;
            this.name = name;
            this.priceVND = priceVND;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getPriceVND() {
            return priceVND;
        }
    }
}

/*
Mot dich vu REST PathService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de kiem tra cach su dung path parameter va query parameter.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi PathService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data la danh sach san pham, moi san pham co id, name, priceVND.

c. Chon mot id co trong danh sach phase 1.

d. Gui GET /api/rest/path/{productId}?studentCode=<ma_sinh_vien>&qCode=<qAlias>&requestId=<requestId>&currency=USD.

e. productId phai hop le va query currency phai bang USD.
 */