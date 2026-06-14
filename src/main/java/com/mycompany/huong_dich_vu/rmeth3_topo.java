package com.mycompany.huong_dich_vu;

import org.json.*;

import java.net.*;
import java.net.http.*;
import java.util.*;

public class rmeth3_topo {
    // {"before":"M6","after":"M7"}
    // {"id":"M5","version":1}
    static String sapXep(List<Dep> deps, List<Version> versions){
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Map<String, Integer> versionMap = new HashMap<>();

        for(Version version : versions){
            String id = version.getId();

            graph.put(id, new ArrayList<>());
            inDegree.put(id, 0);
            versionMap.put(id, version.getVersion());
        }

        for(Dep dep : deps){
            String before = dep.getBefore();
            String after = dep.getAfter();

            graph.get(before).add(after);
            inDegree.put(after, inDegree.get(after) + 1);
        }

        PriorityQueue<String> queue = new PriorityQueue<>((a, b) -> {
            int versionA = versionMap.get(a);
            int versionB = versionMap.get(b);

            if (versionA != versionB) {
                return versionB - versionA; // version cao hơn đứng trước
            }

            return a.compareTo(b); // nếu version bằng nhau thì id nhỏ hơn đứng trước
        });

        for(Version version : versions){
            String id = version.getId();

            if(inDegree.get(id) == 0){
                queue.add(id);
            }
        }

        List<String> res = new ArrayList<>();
        while (!queue.isEmpty()){
            String curr = queue.poll();
            res.add(curr);

            for(String x : graph.get(curr)){
                inDegree.put(x, inDegree.get(x) - 1);
                if(inDegree.get(x) == 0){
                    queue.add(x);
                }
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
        String url = "http://36.50.135.242:2230/api/rest/method";
        String msv = "B21DCDT104";
        String qcode = "JFQetuS8";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/method?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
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
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `modules` và `deps`.
        JSONArray mArr = data.getJSONArray("modules");
        JSONArray dArr = data.getJSONArray("deps");

        // c. Sắp xếp topo, nhưng khi có nhiều module sẵn sàng thì ưu tiên module có version cao hơn.
        //  Ví dụ: nếu thứ tự cuối là `M2,M4,M1` thì `answer` là `M2,M4,M1`.
        List<Dep> deps = new ArrayList<>();
        for(int i = 0; i < dArr.length(); i++){
            JSONObject dep = dArr.getJSONObject(i);
            String before = dep.getString("before");
            String after = dep.getString("after");

            Dep d = new Dep(before, after);
            deps.add(d);
        }

        List<Version> versions = new ArrayList<>();
        for(int i = 0; i < mArr.length(); i++){
            JSONObject version = mArr.getJSONObject(i);
            String id = version.getString("id");
            int vers = version.getInt("version");

            Version v = new Version(id, vers);
            versions.add(v);
        }

        String ans = sapXep(deps, versions);

        // d. Gửi PUT /api/rest/method/{requestId} với body JSON gồm studentCode, qCode và answer.
        JSONObject postBody = new JSONObject();
        postBody.put("studentCode", msv);
        postBody.put("qCode", qcode);
        postBody.put("answer", ans);

        HttpRequest putReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + requestId))
                .header("Content-Type", "json/application")
                .PUT(HttpRequest.BodyPublishers.ofString(postBody.toString()))
                .build();

        HttpResponse putRes = client.send(
                putReq,
                HttpResponse.BodyHandlers.ofString()
        );
    }
    static class Dep {
        String before;
        String after;


        public Dep(String before, String after) {
            this.before = before;
            this.after = after;
        }

        public String getBefore() {
            return before;
        }

        public String getAfter() {
            return after;
        }
    }

    static class Version {
        String id;
        int version;

        public Version(String id, int version) {
            this.id = id;
            this.version = version;
        }

        public String getId() {
            return id;
        }

        public int getVersion() {
            return version;
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de xu ly cac bai toan mo phong phuong thuc xu ly, trang thai va quan he phu thuoc. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `modules` va `deps`.

c. Sap xep topo, nhung khi co nhieu module san sang thi uu tien module co version cao hon.

d. Gui PUT /api/rest/method/{requestId} voi body JSON gom studentCode, qCode va answer.

e. Vi du: neu thu tu cuoi la `M2,M4,M1` thi `answer` la `M2,M4,M1`.

(Topo la cach xep thu tu cong viec co phu thuoc. Neu co A -> B thi A phai dung truoc B. Voi Kahn, ta luon chon cac task chua co phu thuoc dau vao (in-degree = 0), dua vao ket qua, roi loai anh huong cua chung de tim task tiep theo)

Luu y: requestId lay tu phase 1 va truyen tren path /api/rest/method/{requestId}.
 */
