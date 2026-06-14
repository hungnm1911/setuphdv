package com.mycompany.khong_biet_alm;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class rpath5_dijkstra {

    static String dijkstra(List<String> nodes, List<Edge> edges, String start, String end) {
        Map<String, List<Edge>> graph = new HashMap<>();

        for (String node : nodes) {
            graph.put(node, new ArrayList<>());
        }

        for (Edge e : edges) {
            graph.get(e.from).add(e);

            // Nếu đề coi graph là vô hướng thì mở dòng này:
            // graph.get(e.to).add(new Edge(e.to, e.from, e.weight));
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String node : nodes) {
            dist.put(node, Integer.MAX_VALUE);
        }

        dist.put(start, 0);

        while (true) {
            String u = null;
            int minDist = Integer.MAX_VALUE;

            // Tìm node chưa xét có dist nhỏ nhất
            for (String node : nodes) {
                if (!visited.contains(node) && dist.get(node) < minDist) {
                    minDist = dist.get(node);
                    u = node;
                }
            }

            if (u == null) break;
            if (u.equals(end)) break;

            visited.add(u);

            for (Edge e : graph.get(u)) {
                String v = e.to;
                int w = e.weight;

                if (dist.get(u) + w < dist.get(v)) {
                    dist.put(v, dist.get(u) + w);
                    parent.put(v, u);
                }
            }
        }

        int cost = dist.get(end);

        List<String> path = new ArrayList<>();
        String cur = end;

        while (cur != null) {
            path.add(cur);
            cur = parent.get(cur);
        }

        Collections.reverse(path);

        String pathStr = String.join("->", path);

        return cost + "|" + pathStr;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "wlIMyuvw";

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
        System.out.println("GET body = " + getBody);

        JSONObject body = new JSONObject(getBody);
        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `nodes`, `edges`, `start`, `end`.
        JSONArray nodeArr = data.getJSONArray("nodes");
        JSONArray edgeArr = data.getJSONArray("edges");

        String start = data.getString("start");
        String end = data.getString("end");

        List<String> nodes = new ArrayList<>();
        for (int i = 0; i < nodeArr.length(); i++) {
            nodes.add(nodeArr.getString(i));
        }

        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < edgeArr.length(); i++) {
            JSONObject obj = edgeArr.getJSONObject(i);

            String from = obj.getString("from");
            String to = obj.getString("to");
            int weight = obj.getInt("weight");

            edges.add(new Edge(from, to, weight));
        }

        // c. Tính đường đi ngắn nhất giữa `start` và `end` bằng Dijkstra.
        String ans = dijkstra(nodes, edges, start, end);
        System.out.println("answer = " + ans);

        // d. Gửi POST /api/rest/path/submit với body JSON gồm studentCode, qCode, requestId và answer.
        // Ví dụ: nếu chi phí là `21` và đường đi là `P1->P2->P5` thì `answer` là `21|P1->P2->P5`.
        String encodedAns = URLEncoder.encode(ans, StandardCharsets.UTF_8);

        String submitUrl = url + "/submit"
                + "?studentCode=" + msv
                + "&qCode=" + qcode
                + "&requestId=" + requestId
                + "&answer=" + encodedAns;

        HttpRequest submitReq = HttpRequest.newBuilder()
                .uri(URI.create(submitUrl))
                .GET()
                .build();

        HttpResponse<String> submitRes = client.send(
                submitReq,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println("SUBMIT status = " + submitRes.statusCode());
        System.out.println("SUBMIT body = " + submitRes.body());
    }

    static class Edge {
        String from;
        String to;
        int weight;

        public Edge(String from, String to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de xu ly cac bai toan lua chon ban ghi va tim duong di. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `nodes`, `edges`, `start`, `end`.

c. Tinh duong di ngan nhat giua `start` va `end` bang Dijkstra.

d. Gui POST /api/rest/path/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu chi phi la `21` va duong di la `P1->P2->P5` thi `answer` la `21|P1->P2->P5`.
 */