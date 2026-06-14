package com.mycompany.huong_dich_vu;

import org.json.*;

import java.net.*;
import java.net.http.*;
import java.util.*;

public class rmeth6_topo_task {
    /*
    input :
    T1 -> T4
    T1 -> T7

    T2 -> T4
    T2 -> T5
    T2 -> T7

    T3 -> T4
    T3 -> T5
    T3 -> T7

    T4 -> T5
    T4 -> T6
    T4 -> T7

    T5 -> T7

    inDegree:
    T1: 0
    T2: 0
    T3: 0
    T4: 3
    T5: 3
    T6: 1
    T7: 5

    graph:
    T1 : T4, T7 (các task này phụ thuộc vào T1)
    T2 : T4, T5, T7
    T3 : T4, T5, T7
    T4 : T5, T6, T7
    T5 : T7
     */

    static String topoSort(String[] tasks, List<Dep> deps) {
        // Map graph lưu tất cả các task phụ thuộc vào task ở key
        // T1 : T4, t7
        Map<String, List<String>> graph = new HashMap<>();

        // Map inDegree lưu số phụ thuộc của task
        // T4 : 3
        Map<String, Integer> inDegree = new HashMap<>();

        // Khởi tạo graph và inDegree
        for (String task : tasks) {
            graph.put(task, new ArrayList<>());
            inDegree.put(task, 0);
        }

        // Dựa vào input, điền thông tin của mảng graph và inDegree
        for (Dep dep : deps) {
            String before = dep.getBefore();
            String after = dep.getAfter();

            graph.get(before).add(after);
            inDegree.put(after, inDegree.get(after) + 1);
        }

        // khởi tạo queqe để xử lý task theo thứ tự FIFO ( dùng PriorityQueue để task nhỏ hơn được xếp trước )
        // queqe chỉ add task có inDegree = 0
        Queue<String> queue = new PriorityQueue<>();

        // Các task ko bị phụ thuộc vào task khác (ko đứng sau task khác)
        // hay nói cách khác là inDegree = 0 thì sẽ dc đẩy vào queqe
        for (String task : tasks) {
            if (inDegree.get(task) == 0) {
                queue.add(task);
            }
        }

        // Mảng kết quả để in output
        List<String> result = new ArrayList<>();

        while (!queue.isEmpty()) {
            // lấy phần tử đầu tiên của queqe và xóa nó đi
            String current = queue.poll();
            result.add(current);

            // xóa phụ thuộc của task current lên các task mà đang phụ thuộc vào task current :
            // Duyệt qua các task đang phụ thuộc vào current
            for (String next : graph.get(current)) {
                // giảm phụ thuộc của task đang phụ thuộc vào current đi 1
                inDegree.put(next, inDegree.get(next) - 1);

                if (inDegree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }

        return String.join(",", result);
    }


    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/method";
        String msv = "B21DCDT104";
        String qcode = "ZhNhl8qL";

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

        // b. Server trả về `data` là object gồm `tasks` và `deps`.
        JSONArray dArr = data.getJSONArray("deps");
        JSONArray tArr = data.getJSONArray("tasks");

        // c. Sắp xếp topo các task bằng Kahn để tôn trọng mọi quan hệ phụ thuộc.
        // Ví dụ: nếu thứ tự hợp lệ là `T1,T2,T4,T3` thì `answer` là `T1,T2,T4,T3`.
        List<Dep> deps = new ArrayList<>();

        for (int i = 0; i < dArr.length(); i++) {
            JSONObject dep = dArr.getJSONObject(i);

            String before = dep.getString("before");
            String after = dep.getString("after");

            deps.add(new Dep(before, after));
        }

        String[] tasks = new String[tArr.length()];

        for (int i = 0; i < tasks.length; i++) {
            tasks[i] = tArr.getString(i);
        }

        String answer = topoSort(tasks, deps);

        // d. Gửi PUT /api/rest/method/{requestId} với body JSON gồm studentCode, qCode và answer.
        JSONObject putBody = new JSONObject();
        putBody.put("studentCode", msv);
        putBody.put("qCode", qcode);
        putBody.put("answer", answer);

        HttpRequest putReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + requestId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(putBody.toString()))
                .build();

        HttpResponse<String> putRes = client.send(
                putReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println(putRes.body());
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
}
/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/method de xu ly cac bai toan mo phong phuong thuc xu ly, trang thai va quan he phu thuoc. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/method?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `tasks` va `deps`.

c. Sap xep topo cac task bang Kahn de ton trong moi quan he phu thuoc.

d. Gui PUT /api/rest/method/{requestId} voi body JSON gom studentCode, qCode va answer.

e. Vi du: neu thu tu hop le la `T1,T2,T4,T3` thi `answer` la `T1,T2,T4,T3`.

(Topo la cach xep thu tu cong viec co phu thuoc. Neu co A -> B thi A phai dung truoc B. Voi Kahn, ta luon chon cac task chua co phu thuoc dau vao (in-degree = 0), dua vao ket qua, roi loai anh huong cua chung de tim task tiep theo)

Luu y: requestId lay tu phase 1 va truyen tren path /api/rest/method/{requestId}.
 */