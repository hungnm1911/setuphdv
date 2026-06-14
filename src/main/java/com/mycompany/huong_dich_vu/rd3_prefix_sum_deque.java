package com.mycompany.huong_dich_vu;

import java.net.http.*;
import java.net.*;

import org.json.*;

// 0 1 2 3 4

public class rd3_prefix_sum_deque {
    static void khoiTao(int[] a, int k){
        for(int i = 1; i <= k; i++){
            a[i] = i;
        }
    }

    static boolean sinh(int[] a, int n, int k){
        int i = k;

        while (i >= 1 && a[i] == n - k + i){
            --i;
        }

        if(i == 0) return false;

        a[i]++;
        for(int j = i + 1; j <= k; j++){
            a[j] = a[j - 1] + 1;
        }

        return true;
    }

    // vì sinh tổ hợp lấy ngẫu nhiên k số trong n số
    // đề bài yc : lấy k số liên tiếp -> chỉ lấy các cấu hình có các phần tử liền nhau (và tăng dần)
    static boolean check(int[] a, int k){
        for(int i = 1; i <= k - 1; i++){
            if(a[i] + 1 != a[i + 1]){
                return false;
            }
        }
        return true;
    }

    static int prefixSum(int[] nums, int K){
        int n = nums.length;
        int maxSum = 0;

        for(int k = 1; k <= K; k++){
            int[] a = new int[k + 1];
            khoiTao(a, k);

            boolean ok = true;
            while (ok){
                if(check(a, k)){
                    int sum = 0;
                    for(int i = 1; i <= k; i++){
                        int index = a[i] - 1;
                        sum += nums[index];
                    }

                    if(sum > maxSum){
                        maxSum = sum;
                    }
                }

                ok = sinh(a, n, k);
            }
        }

        return maxSum;
    }

    public static void main(String[] args) throws Exception {
        String url = "http://36.50.135.242:2230/api/rest/data";
        String msv = "B21DCDT104";
        String qcode = "pJirgRzM";

        HttpClient client = HttpClient.newHttpClient();

        // a. Gửi GET /api/rest/data?studentCode=<mã_sinh_viên>&qCode=<qAlias> để nhận JSON gồm requestId và data.
        String getURL = url + "?studentCode=B21DCDT104&qCode=pJirgRzM";

        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(getURL))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(
                getReq,
                HttpResponse.BodyHandlers.ofString());

        String getBody = getRes.body();
        JSONObject body = new JSONObject(getBody);

        String requestId = body.getString("requestId");
        JSONObject data = body.getJSONObject("data");

        System.out.println(data);

        // b. Server trả về `data` là object gồm `values` (mảng số nguyên) và `k`.
        JSONArray vArr = data.getJSONArray("values");
        int k = data.getInt("k");

        // c. Tìm tổng lớn nhất của mọi đoạn con liên tiếp có độ dài không vượt quá `k` bằng prefix sum và deque.
        // Ví dụ: nếu `values=[-1,4,2,-3,5]` và `k=3` thì `answer` là `7`.
        int[] nums = new int[vArr.length()];
        for(int i = 0; i < vArr.length(); i++){
            int num = vArr.getInt(i);
            nums[i] = num;
        }

        int ans = prefixSum(nums, k);

        // d. Gửi POST /api/rest/data/submit với body JSON gồm studentCode, qCode, requestId và answer.
        JSONObject POSTBody = new JSONObject();
        POSTBody.put("studentCode", msv);
        POSTBody.put("qCode", qcode);
        POSTBody.put("requestId", requestId);
        POSTBody.put("answer", ans);

        String postBody = POSTBody.toString();

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(url + "/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(postBody))
                .build();

        HttpResponse postRes = client.send(
                postReq,
                HttpResponse.BodyHandlers.ofString());
    }
}
/*
Mot dich vu REST duoc trien khai tren server tai URL http://<Exam_IP>:2230/api/rest/data de xu ly cac bai toan voi du lieu dang mang, chuoi ma va so lieu.

Yeu cau: Viet chuong trinh tai may tram (REST client) de giao tiep voi dich vu va thuc hien cac cong viec sau.

a. Gui GET /api/rest/data?studentCode=<ma_sinh_vien>&qCode=<qAlias> de nhan JSON gom requestId va data.

b. Server tra ve data la object gom:

* values (mang so nguyen)
* k

c. Tim tong lon nhat cua moi doan con lien tiep co do dai khong vuot qua k bang ky thuat prefix sum va deque.

d. Gui POST /api/rest/data/submit voi body JSON gom:

* studentCode
* qCode
* requestId
* answer

e. Vi du:

Ví dụ: nếu `values=[-1,4,2,-3,5]` và `k=3` thì `answer` là `7`
 */