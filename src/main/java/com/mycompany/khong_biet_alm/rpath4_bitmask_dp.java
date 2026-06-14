package com.mycompany.khong_biet_alm;

import java.util.*;
import java.net.http.*;
import java.net.*;
import org.json.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class rpath4_bitmask_dp {

    static final int INF = 1_000_000_000;

    static DijkstraResult dijkstra(List<String> nodes, Map<String, List<Edge>> graph, String start) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String node : nodes) {
            dist.put(node, INF);
        }

        dist.put(start, 0);

        while (true) {
            String u = null;
            int minDist = INF;

            // Tìm node chưa xét có khoảng cách nhỏ nhất
            for (String node : nodes) {
                if (!visited.contains(node) && dist.get(node) < minDist) {
                    minDist = dist.get(node);
                    u = node;
                }
            }

            if (u == null) {
                break;
            }

            visited.add(u);

            // Cập nhật khoảng cách từ u sang các node kề
            for (Edge e : graph.get(u)) {
                String v = e.to;
                int w = e.weight;

                if (dist.get(u) != INF && dist.get(u) + w < dist.get(v)) {
                    dist.put(v, dist.get(u) + w);
                    parent.put(v, u);
                }
            }
        }

        return new DijkstraResult(dist, parent);
    }

    static List<String> getPath(String start, String end, Map<String, String> parent) {
        List<String> path = new ArrayList<>();

        String cur = end;

        while (cur != null) {
            path.add(cur);

            if (cur.equals(start)) {
                break;
            }

            cur = parent.get(cur);
        }

        Collections.reverse(path);
        return path;
    }

    static String solve(List<String> nodes, List<Edge> edges, String start, String end, List<String> mandatory) {
        Map<String, List<Edge>> graph = new HashMap<>();

        for (String node : nodes) {
            graph.put(node, new ArrayList<>());
        }

        // Build graph vô hướng
        for (Edge e : edges) {
            graph.get(e.from).add(new Edge(e.from, e.to, e.weight));
            graph.get(e.to).add(new Edge(e.to, e.from, e.weight));
        }

        int m = mandatory.size();

        // points gồm: start, các mandatory, end
        List<String> points = new ArrayList<>();
        points.add(start);

        for (String x : mandatory) {
            points.add(x);
        }

        points.add(end);

        int p = points.size();

        int[][] cost = new int[p][p];
        List<String>[][] path = new ArrayList[p][p];

        // Chạy Dijkstra từ từng điểm quan trọng
        for (int i = 0; i < p; i++) {
            String from = points.get(i);

            DijkstraResult result = dijkstra(nodes, graph, from);

            for (int j = 0; j < p; j++) {
                String to = points.get(j);

                cost[i][j] = result.dist.get(to);
                path[i][j] = getPath(from, to, result.parent);
            }
        }

        int fullMask = (1 << m) - 1;

        int[][] dp = new int[1 << m][m];
        int[][] parentMask = new int[1 << m][m];
        int[][] parentLast = new int[1 << m][m];

        for (int mask = 0; mask < (1 << m); mask++) {
            Arrays.fill(dp[mask], INF);
            Arrays.fill(parentMask[mask], -1);
            Arrays.fill(parentLast[mask], -1);
        }

        // Khởi tạo: đi từ start đến từng mandatory
        for (int i = 0; i < m; i++) {
            int pointIndex = i + 1; // mandatory i nằm ở points[i + 1]
            int mask = 1 << i;

            if (cost[0][pointIndex] != INF) {
                dp[mask][i] = cost[0][pointIndex];
            }
        }

        // Bitmask DP
        for (int mask = 0; mask < (1 << m); mask++) {
            for (int last = 0; last < m; last++) {
                if (dp[mask][last] == INF) {
                    continue;
                }

                for (int next = 0; next < m; next++) {
                    // Nếu next đã đi qua rồi thì bỏ qua
                    if ((mask & (1 << next)) != 0) {
                        continue;
                    }

                    int lastPointIndex = last + 1;
                    int nextPointIndex = next + 1;

                    if (cost[lastPointIndex][nextPointIndex] == INF) {
                        continue;
                    }

                    int newMask = mask | (1 << next);
                    int newCost = dp[mask][last] + cost[lastPointIndex][nextPointIndex];

                    if (newCost < dp[newMask][next]) {
                        dp[newMask][next] = newCost;
                        parentMask[newMask][next] = mask;
                        parentLast[newMask][next] = last;
                    }
                }
            }
        }

        int bestCost = INF;
        int bestLast = -1;

        // Sau khi ghé hết mandatory, đi tiếp đến end
        for (int last = 0; last < m; last++) {
            int lastPointIndex = last + 1;
            int endPointIndex = p - 1;

            if (dp[fullMask][last] == INF || cost[lastPointIndex][endPointIndex] == INF) {
                continue;
            }

            int totalCost = dp[fullMask][last] + cost[lastPointIndex][endPointIndex];

            if (totalCost < bestCost) {
                bestCost = totalCost;
                bestLast = last;
            }
        }

        // Truy vết thứ tự mandatory đã đi qua
        List<Integer> order = new ArrayList<>();

        int curMask = fullMask;
        int curLast = bestLast;

        while (curLast != -1) {
            order.add(curLast);

            int oldMask = parentMask[curMask][curLast];
            int oldLast = parentLast[curMask][curLast];

            curMask = oldMask;
            curLast = oldLast;
        }

        Collections.reverse(order);

        // Ghép các điểm quan trọng thành route
        List<Integer> routePoints = new ArrayList<>();
        routePoints.add(0); // start

        for (int x : order) {
            routePoints.add(x + 1); // mandatory
        }

        routePoints.add(p - 1); // end

        // Chỉ in các điểm quan trọng, không bung đường đi Dijkstra
        List<String> answerPath = new ArrayList<>();

        for (int idx : routePoints) {
            answerPath.add(points.get(idx));
        }

        return bestCost + "|" + String.join("->", answerPath);
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/path";
        String msv = "B21DCDT104";
        String qcode = "jslY0Ol4";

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

        System.out.println("GET status = " + getRes.statusCode());
        System.out.println("GET body = " + getBody);

        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        // b. Server trả về `data` là object gồm `nodes`, `edges`, `start`, `end` và `mandatory`.
        JSONArray nodeArr = data.getJSONArray("nodes");
        JSONArray edgeArr = data.getJSONArray("edges");
        JSONArray mandatoryArr = data.getJSONArray("mandatory");

        // c. Tìm lộ trình ngắn nhất đi từ `start` đến `end` và ghé đủ mọi điểm trong `mandatory` bằng bitmask DP.
        // Ví dụ: nếu lộ trình tốt nhất là `P1->P3->P4->P6` với chi phí `32` thì `answer` là `32|P1->P3->P4->P6`.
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

        List<String> mandatory = new ArrayList<>();

        for (int i = 0; i < mandatoryArr.length(); i++) {
            mandatory.add(mandatoryArr.getString(i));
        }

        String ans = solve(nodes, edges, start, end, mandatory);

        System.out.println("answer = " + ans);

        // d. Gửi POST /api/rest/path/submit với body JSON gồm studentCode, qCode, requestId và answer.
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

        Edge(String from, String to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    static class DijkstraResult {
        Map<String, Integer> dist;
        Map<String, String> parent;

        DijkstraResult(Map<String, Integer> dist, Map<String, String> parent) {
            this.dist = dist;
            this.parent = parent;
        }
    }
}

/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/path de xu ly cac bai toan lua chon ban ghi va tim duong di. Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/path?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve `data` la object gom `nodes`, `edges`, `start`, `end` va `mandatory`.

c. Tim lo trinh ngan nhat di tu `start` den `end` va ghe du moi diem trong `mandatory` bang bitmask DP.

d. Gui POST /api/rest/path/submit voi body JSON gom studentCode, qCode, requestId va answer.

e. Vi du: neu lo trinh tot nhat la `P1->P3->P4->P6` voi chi phi `32` thi `answer` la `32|P1->P3->P4->P6`.
 */