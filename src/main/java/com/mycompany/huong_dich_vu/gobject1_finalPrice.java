package com.mycompany.huong_dich_vu;

public class gobject1_finalPrice {
//
//    static String tinhFinalPrice(String data) {
//        JSONObject obj = new JSONObject(data);
//
//        double price = obj.getDouble("price");
//        double taxRate = obj.getDouble("taxRate");
//        double discount = obj.getDouble("discount");
//
//        double finalPrice = price * (1 + taxRate / 100.0) - discount;
//
//        return String.format(Locale.US, "%.2f", finalPrice);
//    }
//
//    public static void main(String[] args) throws Exception {
//        String host = "36.50.135.242";
//        int port = 2240;
//
//        String msv = "B21DCDT104";
//        String qcode = "piklsphf";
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
//            // c. Tính finalPrice
//            String answer = tinhFinalPrice(data);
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
Mot dich vu gRPC JudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan voi doi tuong qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi JudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi cong 2240 va goi JudgeService.Request voi ma sinh vien va alias runtime duoc giao.

b. Server tra ve request_id va data la chuoi JSON san pham gom cac truong: name, price, taxRate, discount.

c. Tinh finalPrice theo cong thuc:

finalPrice = price * (1 + taxRate / 100) - discount

Trong bai nay, discount la so tien giam truc tiep, khong phai phan tram giam gia.

d. Goi JudgeService.Submit voi answer la finalPrice duoi dang chuoi, duoc lam tron den 2 chu so thap phan.

e. Sai so toi da duoc chap nhan la 0.01.

 */