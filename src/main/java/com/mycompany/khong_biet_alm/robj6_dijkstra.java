package com.mycompany.khong_biet_alm;

import java.net.URI;
import java.net.http.*;
import java.util.*;
import org.json.*;

public class robj6_dijkstra {

    static class Edge {
        String to;
        int weight;

        Edge(String to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    static class Node {
        String name;
        int dist;

        Node(String name, int dist) {
            this.name = name;
            this.dist = dist;
        }
    }

    static String dijkstra(JSONArray nodes, JSONArray edges, String start, String end) {
        Map<String, List<Edge>> graph = new HashMap<>();
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();

        // Khởi tạo graph
        for (int i = 0; i < nodes.length(); i++) {
            String node = nodes.getString(i);
            graph.put(node, new ArrayList<>());
            dist.put(node, Integer.MAX_VALUE);
        }

        // Thêm cạnh vào graph
        for (int i = 0; i < edges.length(); i++) {
            JSONObject e = edges.getJSONObject(i);

            String from = e.getString("from");
            String to = e.getString("to");
            int weight = e.getInt("weight");

            graph.get(from).add(new Edge(to, weight));

            // Nếu đề coi cạnh là 2 chiều thì mở dòng này:
            // graph.get(to).add(new Edge(from, weight));
        }

        PriorityQueue<Node> pq = new PriorityQueue<>(
                (a, b) -> a.dist - b.dist
        );

        dist.put(start, 0);
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();

            String u = current.name;
            int currentDist = current.dist;

            if (currentDist > dist.get(u)) {
                continue;
            }

            for (Edge edge : graph.get(u)) {
                String v = edge.to;
                int newDist = dist.get(u) + edge.weight;

                if (newDist < dist.get(v)) {
                    dist.put(v, newDist);
                    parent.put(v, u);
                    pq.add(new Node(v, newDist));
                }
            }
        }

        // Truy vết đường đi
        List<String> path = new ArrayList<>();
        String cur = end;

        while (cur != null) {
            path.add(cur);
            cur = parent.get(cur);
        }

        Collections.reverse(path);

        String pathStr = String.join("->", path);
        int cost = dist.get(end);

        return cost + "|" + pathStr;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/object";
        String msv = "B21DCDT104";
        String qcode = "mGLKM6qn";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/object?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "?studentCode=" + msv + "&qCode=" + qcode))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString()
        );

        String getBody = getRes.body();
        System.out.println("GET body = " + getBody);

        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `nodes`, `edges`, `start`, `end`.
        JSONArray nodes = data.getJSONArray("nodes");
        JSONArray edges = data.getJSONArray("edges");


        String start = data.getString("start");
        String end = data.getString("end");

        // c. Dùng Dijkstra để tìm đường đi ngắn nhất từ `start` đến `end`.
        // Ví dụ: nếu đường đi ngắn nhất là `N1->N3->N5` với chi phí `17` thì `answer` là `17|N1->N3->N5`.
        String answer = dijkstra(nodes, edges, start, end);

        System.out.println("Answer = " + answer);

        // d. Gửi POST /api/rest/object/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject postBody = new JSONObject();
        postBody.put("studentCode", msv);
        postBody.put("qCode", qcode);
        postBody.put("requestId", requestId);
        postBody.put("answer", answer);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody.toString()))
                .build();

        HttpResponse<String> postRes = client.send(
                postReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("POST status = " + postRes.statusCode());
        System.out.println("POST body = " + postRes.body());
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/object de xu ly cac bai toan voi doi tuong. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/object?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `nodes`, `edges`, `start`, `end`.

c. Dung Dijkstra de tim duong di ngan nhat tu `start` den `end`.

d. Gui POST /api/rest/object/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu duong di ngan nhat la `N1->N3->N5` voi chi phi `17` thi `answer` la `17|N1->N3->N5`.
 */