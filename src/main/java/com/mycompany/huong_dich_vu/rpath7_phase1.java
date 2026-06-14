package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;

public class rpath7_phase1 {

    static Invoice chonInvoice(List<Invoice> invoices) {
        // Đề chỉ yêu cầu chọn một id tồn tại trong danh sách
        return invoices.get(1);
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "WeByWhhy";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET phase 1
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

        // b. Server trả về data là danh sách invoice
        JSONArray data = body.getJSONArray("data");

        List<Invoice> invoices = new ArrayList<>();

        for (int i = 0; i < data.length(); i++) {
            JSONObject obj = data.getJSONObject(i);

            String id = String.valueOf(obj.get("id"));
            String customer = obj.getString("customer");
            int totalVND = obj.getInt("totalVND");

            invoices.add(new Invoice(id, customer, totalVND));
        }

        // c. Chọn một id tồn tại trong danh sách phase 1
        Invoice selected = chonInvoice(invoices);
        String invoiceId = selected.getId();

        // d. Gửi GET /api/rest/path/{invoiceId}?...&currency=USD
        String detailUrl = url + "/" + invoiceId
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

    static class Invoice {
        String id;
        String customer;
        int totalVND;

        public Invoice(String id, String customer, int totalVND) {
            this.id = id;
            this.customer = customer;
            this.totalVND = totalVND;
        }

        public String getId() {
            return id;
        }

        public String getCustomer() {
            return customer;
        }

        public int getTotalVND() {
            return totalVND;
        }
    }
}

/*
Mot dich vu REST PathService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de kiem tra cach su dung path parameter va query parameter.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi PathService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data la danh sach invoice, moi invoice co id, customer, totalVND.

c. Chon mot id ton tai trong danh sach phase 1.

d. Gui GET /api/rest/path/{invoiceId}?studentCode=<ma_sinh_vien>&qCode=<qAlias>&requestId=<requestId>&currency=USD.

e. invoiceId phai hop le, requestId phai dung, va currency phai bang USD.
 */