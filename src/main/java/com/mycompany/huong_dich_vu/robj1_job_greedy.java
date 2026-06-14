/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;
import java.util.*;
import org.json.*;

/**
 *
 * @author manhung
 */
public class robj1_job_greedy {
    // {"start":2,"end":4,"id":"J4"},{"start":2,"end":3,"id":"J3"}
    static String chongLap(List<Job> list){
        Collections.sort(list, new Comparator<Job>(){
            @Override
            public int compare(Job o1, Job o2) {
                // Ưu tiên job end trước lên trước (end trước sẽ có nhiều thời gian cho job sau hơn)
                if(o1.getEnd() != o2.getEnd()){
                    return o1.getEnd() - o2.getEnd();
                }
                
                // start ưu tiên sau end, chọn job start trước để xét theo đúng thời gian
                return o1.getStart() - o2.getStart();
            }
        });
        
        int lastEnd = list.get(0).getStart();
        
        List<String> res = new ArrayList<>();
        for(Job x : list){
            int startCurrJob = x.getStart();
            
            if(startCurrJob >= lastEnd){
                res.add(x.getId());
                lastEnd = x.getEnd();
            }
        }
        
        StringBuilder sb = new StringBuilder();
        for(String x : res){
            sb.append(x).append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        
        return sb.toString();
    }
    
    public static void main(String[] args) throws Exception{
        String url = "http://36.50.135.242:2230/api/rest/object";
        String msv = "B21DCDT104";
        String qcode = "ErqEDGQV";
        
        HttpClient client = HttpClient.newHttpClient();
        
        // a. Gửi GET /api/rest/object?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=B21DCDT104&qCode=ErqEDGQV"))
                .GET()
                .build();
        
        HttpResponse<String> getRes = client.send(getReq, HttpResponse.BodyHandlers.ofString());
        
        String getBody = getRes.body();
        JSONObject body = new JSONObject(getBody);
        
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");
        
        // b. Server trả về `data` là object gồm danh sách `jobs`.
        JSONArray jobs = data.getJSONArray("jobs");
        
        // c. Chọn nhiều job không chồng lấp nhất bằng greedy theo thời điểm kết thúc.
        // Ví dụ: nếu chọn được `J1`, `J3`, `J5` thì `answer` là `J1,J3,J5`.
        List<Job> list = new ArrayList<>();
        
        for(int i = 0; i < jobs.length(); i++){
            JSONObject job = jobs.getJSONObject(i);
            
            int start = job.getInt("start");
            int end = job.getInt("end");
            String id = job.getString("id");
            
            Job j = new Job(start, end, id);
            list.add(j);
        }
        
        String ans = chongLap(list);
        
        //d. d. Gửi POST /api/rest/object/submit với body JSON gồm studentCode, qCode, requestId và answer.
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
    
    // {"start":2,"end":4,"id":"J4"},{"start":2,"end":3,"id":"J3"}
    static class Job{
        int start;
        int end;
        String id;

        public Job(int start, int end, String id) {
            this.start = start;
            this.end = end;
            this.id = id;
        }

        public int getStart() {
            return start;
        }

        public void setStart(int start) {
            this.start = start;
        }

        public int getEnd() {
            return end;
        }

        public void setEnd(int end) {
            this.end = end;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Job{" + "start=" + start + ", end=" + end + ", id=" + id + '}';
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/object de xu ly cac bai toan voi doi tuong. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/object?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom danh sach `jobs`.

c. Chon nhieu job khong chong lap nhat bang greedy theo thoi diem ket thuc.

d. Gui POST /api/rest/object/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu chon duoc `J1`, `J3`, `J5` thi `answer` la `J1,J3,J5`.
 */
