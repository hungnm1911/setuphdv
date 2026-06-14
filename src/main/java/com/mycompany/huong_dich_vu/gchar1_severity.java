package com.mycompany.huong_dich_vu;

public class gchar1_severity {
//
//    static String sapXepTu(String data) {
//        String[] arr = data.split(",");
//
//        List<String> words = new ArrayList<>();
//
//        for (String s : arr) {
//            words.add(s.trim());
//        }
//
//        words.sort(String.CASE_INSENSITIVE_ORDER);
//
//        return String.join(",", words);
//    }
//
//    public static void main(String[] args) throws Exception {
//        String host = "36.50.135.242";
//        int port = 2240;
//
//        String msv = "B21DCDT104";
//        String qcode = "ApNOyxRd";
//
//        ManagedChannel channel = ManagedChannelBuilder
//                .forAddress(host, port)
//                .usePlaintext()
//                .build();
//
//        try {
//            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
//                    JudgeServiceGrpc.newBlockingStub(channel);
//
//            // a. Gọi JudgeService.Request
//            JudgeRequest req = JudgeRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .build();
//
//            JudgeResponse res = stub.request(req);
//
//            String requestId = res.getRequestId();
//            String data = res.getData();
//
//            System.out.println("requestId = " + requestId);
//            System.out.println("data = " + data);
//
//            // c. Tách từ và sắp xếp không phân biệt hoa thường
//            String answer = sapXepTu(data);
//
//            System.out.println("answer = " + answer);
//
//            // d. Gọi JudgeService.Submit
//            SubmitRequest submitReq = SubmitRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .setRequestId(requestId)
//                    .setAnswer(answer)
//                    .build();
//
//            SubmitResponse submitRes = stub.submit(submitReq);
//
//            System.out.println("submit status = " + submitRes.getStatus());
//            System.out.println("submit message = " + submitRes.getMessage());
//
//        } finally {
//            channel.shutdown();
//        }
//    }
}

/*
* Mot dich vu gRPC TypedJudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan ve chuoi va ky tu co cau truc qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi TypedJudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi cong 2240 va goi TypedJudgeService.RequestTyped voi ma sinh vien va alias runtime duoc giao.

b. Server tra ve request_id va text batch o che do severity_counts, gom danh sach dong log trong entries.

c. Dem so dong theo severity dau dong, vi du INFO, WARN, ERROR.

d. Tim ma loi dau tien xuat hien trong danh sach theo mau code=....

e. Goi TypedJudgeService.SubmitTyped voi counts la so dong theo severity va values chi c*/