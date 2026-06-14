package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.*;
import java.net.http.*;
import org.json.*;

public class rmeth1_mo_phong_may {
    // Bắt đầu từ trạng thái initialState, chuyển qua lần lượt các trạng thái theo event trong mảng events
    // (mỗi state sẽ chuyển sang state khác với mỗi event khác nhau),
    // đối chiếu xem trạng thái tiếp theo là gì trong list transactions
    static String xuLyMayTram(String currState,List<Transaction> transactions, String[] events){
        for(String e : events){
            for(Transaction transaction : transactions){
                String from = transaction.getFrom();
                String to = transaction.getTo();
                String event = transaction.getEvent();

                if(currState.equals(from) && e.equals(event)){
                    currState = to;
                    break;
                }
            }
        }

        return currState;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/method";
        String msv = "B21DCDT104";
        String qcode = "FGg2rvok";

        HttpClient client = HttpClient.newHttpClient();

        //a. Gửi GET /api/rest/method?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=FGg2rvok"))
                .GET()
                .build();

        HttpResponse getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body().toString();
        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `initialState`, `events` và `transitions`.
        String initialState = data.getString("initialState");
        JSONArray transitionsArr = data.getJSONArray("transitions");
        JSONArray eventsArr = data.getJSONArray("events");

        // c. Mô phỏng máy trạng thái theo danh sách sự kiện để lấy trạng thái cuối cùng.
        List<Transaction> transactions = new ArrayList<>();
        for(int i = 0; i < transitionsArr.length(); i++){
            JSONObject transaction = transitionsArr.getJSONObject(i);
            String from = transaction.getString("from");
            String to = transaction.getString("to");
            String event = transaction.getString("event");

            Transaction trans = new Transaction(from, to, event);
            transactions.add(trans);
        }

        String[] events = new String[eventsArr.length()];
        for(int i = 0; i < events.length; i++){
            String e = eventsArr.getString(i);
            events[i] = e;
        }

        String ans = xuLyMayTram(initialState, transactions, events);

        // d. Gửi PUT /api/rest/method/{requestId} với body JSON gồm studentCode, qCode và answer.
        JSONObject PUTBody = new JSONObject();
        PUTBody.put("studentCode", msv);
        PUTBody.put("qCode", qcode);
        PUTBody.put("answer", ans);

        String putBody = PUTBody.toString();

        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + requestId))
                .header("Content-Type", "appication/json")
                .PUT(HttpRequest.BodyPublishers.ofString(putBody))
                .build();

        HttpResponse postResponse = client.send(
                postRequest,
                HttpResponse.BodyHandlers.ofString());
    }

    static class Transaction{
        String from;
        String to;
        String event;

        public Transaction(String from, String to, String event) {
            this.from = from;
            this.to = to;
            this.event = event;
        }

        public String getFrom() {
            return from;
        }

        public String getTo() {
            return to;
        }

        public String getEvent() {
            return event;
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de xu ly cac bai toan mo phong phuong thuc xu ly, trang thai va quan he phu thuoc.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `initialState`, `events` va `transitions`.

c. Mo phong may trang thai theo danh sach su kien de lay trang thai cuoi cung.

d. Gui PUT /api/rest/method/{requestId} voi body JSON gom studentCode, qCode va answer.

Luu y: requestId lay tu phase 1 va truyen tren path.

e. Vi du: neu trang thai cuoi la `ACTIVE` thi `answer` la `ACTIVE`.
 */
