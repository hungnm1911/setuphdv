package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;

/*
Một dịch vụ REST PathService được triển khai trên server tại URL http://<Exam_IP>:2230/api/rest/path để kiểm tra cách sử dụng path parameter và query parameter.

Yêu cầu: Viết chương trình tại máy trạm (REST client) để giao tiếp với PathService và thực hiện các công việc sau.

a. Gửi GET /api/rest/path?studentCode=<mã_sinh_viên>&qCode=<qAlias>. qCode là alias runtime được giao.

b. Server trả về requestId và data là danh sách khách hàng, mỗi phần tử có customerId, status, overdueAmount, page.

c. Chỉ xét khách hàng có status bằng OVERDUE, chọn khách hàng có overdueAmount lớn nhất.

d. Gửi GET /api/rest/path/{customerId}?studentCode=<mã_sinh_viên>&qCode=<qAlias>&requestId=<requestId>&status=OVERDUE&page=<page>.

e. customerId, status và page phải khớp khách hàng đã chọn.
*/

public class rpath3_overdueamount {
    static Customer timKhachHang(List<Customer> customers){
        int bestAmount = 0;
        Customer res = null;

        for(Customer c : customers){
            String status  = c.getStatus();
            int amount = c.getOverdueAmount();

            if(status.equals("OVERDUE")){
                if(amount > bestAmount){
                    bestAmount = amount;
                    res = c;
                }
            }
        }

        return res;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "XRDRf3cn";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/path?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=" + msv + "&qCode=" + qcode))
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

        // b .
        List<Customer> customers = new ArrayList<>();
        for(int i = 0; i < data.length(); i++){
            JSONObject c = data.getJSONObject(i);

            int overdueAmount = c.getInt("overdueAmount");
            String customerId = c.getString("customerId");
            int page = c.getInt("page");
            String status = c.getString("status");

            customers.add(new Customer(overdueAmount, customerId, page, status));
        }

        //c.
        Customer cus = timKhachHang(customers);

        //d.
        String submitUrl = url
                + "/" + cus.getCustomerId()
                + "?" + "studentCode=" + msv
                + "&qCode=" + qcode
                + "&requestId=" + requestId
                + "&status=OVERDUE"
                + "&page=" + cus.getPage();

        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(submitUrl))
                .GET()
                .build();

        HttpResponse<String> submitRes = client.send(
                submitReq,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    static class Customer {
        int overdueAmount;
        String customerId;
        int page;
        String status;

        public Customer(int overdueAmount, String customerId, int page, String status) {
            this.overdueAmount = overdueAmount;
            this.customerId = customerId;
            this.page = page;
            this.status = status;
        }

        public int getOverdueAmount() {
            return overdueAmount;
        }

        public String getCustomerId() {
            return customerId;
        }

        public String getStatus() {
            return status;
        }

        public int getPage() {
            return page;
        }
    }
}
/*
Mot dich vu REST PathService duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de kiem tra cach su dung path parameter va query parameter.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi PathService va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias>. qCode la alias runtime duoc giao.

b. Server tra ve requestId va data la danh sach khach hang, moi phan tu co customerId, status, overdueAmount, page.

c. Chi xet khach hang co status bang OVERDUE, chon khach hang co overdueAmount lon nhat.

d. Gui GET /api/rest/path/{customerId}?studentCode=<ma_sinh_vien>&qCode=<qAlias>&requestId=<requestId>&status=OVERDUE&page=<page>.

e. customerId, status va page phai khop khach hang da chon.
 */