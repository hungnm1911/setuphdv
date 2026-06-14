/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.util.*;
import java.net.*;
import java.net.http.*;
import org.json.*;
/**
 *
 * @author manhung
 */
public class robj4_quote_reliability {
    // {"carrier":"C2","etaDays":4,"reliability":96.51,"baseFee":86.18,"perKgFee":10.47}
    
    // c. Chỉ xét quote có `etaDays <= maxEtaDays`, tính phí và chọn quote rẻ nhất; nếu hòa thì chọn reliability cao hơn.
    //Ví dụ: nếu quote tốt nhất là `C2` với phí `12.50` và `etaDays=3` thì `answer` là `C2|12.50|3`.
    static String best(JSONObject data){
        String orderId = data.getString("orderId");
        double weightKg = data.getDouble("weightKg");
        int maxEtaDays = data.getInt("maxEtaDays");
        JSONArray quotes = data.getJSONArray("quotes");
        
        Quote bestQ = null;
        double bestGia = 0;
        
        for(int i = 0; i < quotes.length(); i++){
            JSONObject q = quotes.getJSONObject(i);
            
            String carrier = q.getString("carrier");
            int etaDays = q.getInt("etaDays");
            double reliability = q.getDouble("reliability");
            double baseFee = q.getDouble("baseFee");
            double perKgFee = q.getDouble("perKgFee");
            
            double gia = baseFee + perKgFee * weightKg;
            
            if(etaDays <= maxEtaDays){
                if(bestQ == null){
                    bestQ = new Quote(carrier, etaDays, reliability, baseFee, perKgFee);
                    bestGia = bestQ.baseFee + bestQ.perKgFee * weightKg;
                }else{
                    if(gia < bestGia){
                        bestQ = new Quote(carrier, etaDays, reliability, baseFee, perKgFee);
                        bestGia = bestQ.baseFee + bestQ.perKgFee * weightKg;
                    }
                    if(gia == bestGia){
                        if(reliability > bestQ.getReliability()){
                            bestQ = new Quote(carrier, etaDays, reliability, baseFee, perKgFee);
                            bestGia = bestQ.baseFee + bestQ.perKgFee * weightKg;
                        }
                    }
                }
            }
        }
        
        StringBuilder sb = new StringBuilder();
        
        sb.append(bestQ.getCarrier()).append("|");
        sb.append(String.format(Locale.US, "%.2f", bestGia)).append("|");
        sb.append(bestQ.getEtaDays());
        
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception{
        String url = "http://36.50.135.242:2230/api/rest/object";
        String msv = "B21DCDT104";
        String qcode = "wZlvMzCp";
        
        HttpClient client = HttpClient.newHttpClient();
        
        // a. Gửi GET /api/rest/object?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=wZlvMzCp"))
                .GET()
                .build();
        
        HttpResponse<String> getResponse = client.send(getRequest, HttpResponse.BodyHandlers.ofString());
        
        String getBody = getResponse.body();
        System.out.println("getBody : ");
        System.out.println(getBody);
        
        JSONObject body = new JSONObject(getBody);
        
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");
        
        // b. Server trả về `data` là object gồm `orderId`, `weightKg`, `maxEtaDays` và `quotes`.
        
        // c. Chỉ xét quote có `etaDays <= maxEtaDays`, tính phí và chọn quote rẻ nhất; nếu hòa thì chọn reliability cao hơn.
        //Ví dụ: nếu quote tốt nhất là `C2` với phí `12.50` và `etaDays=3` thì `answer` là `C2|12.50|3`.
        String ans = best(data);
        
        // d. Gửi POST /api/rest/object/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject POSTBody = new JSONObject();
        POSTBody.put("studentCode", msv);
        POSTBody.put("qCode", qcode);
        POSTBody.put("requestId", requestId);
        POSTBody.put("answer", ans);
        
        String postBody = POSTBody.toString();
        
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build();
        
        HttpResponse postResponse = client.send(postRequest, HttpResponse.BodyHandlers.ofString());
    }
    
    // {"carrier":"C2","etaDays":4,"reliability":96.51,"baseFee":86.18,"perKgFee":10.47}
    static class Quote{
        String carrier;
        int etaDays;
        double reliability;
        double baseFee;
        double perKgFee;

        public Quote(String carrier, int etaDays, double reliability, double baseFee, double perKgFee) {
            this.carrier = carrier;
            this.etaDays = etaDays;
            this.reliability = reliability;
            this.baseFee = baseFee;
            this.perKgFee = perKgFee;
        }

        public String getCarrier() {
            return carrier;
        }

        public void setCarrier(String carrier) {
            this.carrier = carrier;
        }

        public int getEtaDays() {
            return etaDays;
        }

        public void setEtaDays(int etaDays) {
            this.etaDays = etaDays;
        }

        public double getReliability() {
            return reliability;
        }

        public void setReliability(double reliability) {
            this.reliability = reliability;
        }

        public double getBaseFee() {
            return baseFee;
        }

        public void setBaseFee(double baseFee) {
            this.baseFee = baseFee;
        }

        public double getPerKgFee() {
            return perKgFee;
        }

        public void setPerKgFee(double perKgFee) {
            this.perKgFee = perKgFee;
        }

        @Override
        public String toString() {
            return "quote{" + "carrier=" + carrier + ", etaDays=" + etaDays + ", reliability=" + reliability + ", baseFee=" + baseFee + ", perKgFee=" + perKgFee + '}';
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/object de xu ly cac bai toan voi doi tuong. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/object?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `orderId`, `weightKg`, `maxEtaDays` va `quotes`.

c. Chi xet quote co `etaDays <= maxEtaDays`, tinh phi va chon quote re nhat; neu hoa thi chon reliability cao hon.

d. Gui POST /api/rest/object/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu quote tot nhat la `C2` voi phi `12.50` va `etaDays=3` thi `answer` la `C2|12.50|3`.
 */
