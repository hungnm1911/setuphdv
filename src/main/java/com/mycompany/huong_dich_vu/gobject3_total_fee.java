package com.mycompany.huong_dich_vu;

public class gobject3_total_fee {
//
//    static double round2(double x) {
//        return Math.round(x * 100.0) / 100.0;
//    }
//
//    static double tinhTotalFee(CarrierQuote quote, double weightKg) {
//        double totalFee = quote.getBaseFee() + weightKg * quote.getPerKgFee();
//        return round2(totalFee);
//    }
//
//    static ShippingQuoteAnswer solve(ShippingQuoteData data) {
//        double weightKg = data.getWeightKg();
//        int maxEtaDays = data.getMaxEtaDays();
//
//        CarrierQuote best = null;
//        double bestTotalFee = 0;
//
//        for (CarrierQuote quote : data.getQuotesList()) {
//            if (quote.getEtaDays() <= maxEtaDays) {
//                double totalFee = tinhTotalFee(quote, weightKg);
//
//                if (best == null) {
//                    best = quote;
//                    bestTotalFee = totalFee;
//                } else {
//                    if (totalFee < bestTotalFee) {
//                        best = quote;
//                        bestTotalFee = totalFee;
//                    } else if (totalFee == bestTotalFee
//                            && quote.getReliability() > best.getReliability()) {
//                        best = quote;
//                        bestTotalFee = totalFee;
//                    }
//                }
//            }
//        }
//
//        return ShippingQuoteAnswer.newBuilder()
//                .setCarrier(best.getCarrier())
//                .setTotalFee(bestTotalFee)
//                .setEtaDays(best.getEtaDays())
//                .build();
//    }
//
//    public static void main(String[] args) throws Exception {
//        String host = "36.50.135.242";
//        int port = 2240;
//
//        String msv = "B21DCDT104";
//        String qcode = "vjeti64U";
//
//        ManagedChannel channel = ManagedChannelBuilder
//                .forAddress(host, port)
//                .usePlaintext()
//                .build();
//
//        try {
//            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
//                    TypedJudgeServiceGrpc.newBlockingStub(channel);
//
//            // a. Gọi TypedJudgeService.RequestTyped
//            TypedJudgeRequest req = TypedJudgeRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .build();
//
//            TypedJudgeResponse res = stub.requestTyped(req);
//
//            String requestId = res.getRequestId();
//
//            System.out.println("requestId = " + requestId);
//            System.out.println("response = " + res);
//
//            // b. Lấy dữ liệu báo giá vận chuyển
//            ShippingQuoteData data = res.getShippingQuote();
//
//            // c, d. Chọn quote tốt nhất
//            ShippingQuoteAnswer answer = solve(data);
//
//            System.out.println("answer = " + answer);
//
//            // e. SubmitTyped với shipping_quote_answer
//            TypedSubmitRequest submitReq = TypedSubmitRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .setRequestId(requestId)
//                    .setShippingQuoteAnswer(answer)
//                    .build();
//
//            TypedSubmitResponse submitRes = stub.submitTyped(submitReq);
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
Mot dich vu gRPC TypedJudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan voi doi tuong co cau truc qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi TypedJudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi cong 2240 va goi TypedJudgeService.RequestTyped voi ma sinh vien va alias runtime duoc giao.

b. Server tra ve request_id va du lieu bao gia van chuyen gom order_id, weight_kg, max_eta_days va danh sach quotes.

c. Chi xet cac quote co eta_days <= max_eta_days. Tinh:

total_fee = base_fee + weight_kg * per_kg_fee

Lam tron total_fee den 2 chu so thap phan.

d. Chon quote co total_fee nho nhat. Neu co nhieu quote co cung total_fee, chon quote co reliability cao hon.

e. Goi TypedJudgeService.SubmitTyped voi cac gia tri:

* carrier
* total_fee
* eta_days
 */