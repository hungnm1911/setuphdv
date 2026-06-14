package com.mycompany.huong_dich_vu;

public class gdata3_highrisktransactionid {
//
//    static boolean canReview(TransactionRecord t) {
//        boolean dk1 = t.getAmount() >= 5000;
//        boolean dk2 = t.getChargebackCount() >= 2;
//        boolean dk3 = t.getNewDevice() && !t.getCountry().equals("VN");
//
//        return dk1 || dk2 || dk3;
//    }
//
//    static TransactionRiskAnswer solve(List<TransactionRecord> transactions) {
//        List<String> ids = new ArrayList<>();
//        double totalAmount = 0;
//
//        for (TransactionRecord t : transactions) {
//            if (canReview(t)) {
//                ids.add(t.getTransactionId());
//                totalAmount += t.getAmount();
//            }
//        }
//
//        totalAmount = Math.round(totalAmount * 100.0) / 100.0;
//
//        return TransactionRiskAnswer.newBuilder()
//                .addAllHighRiskTransactionIds(ids)
//                .setReviewCount(ids.size())
//                .setTotalHighRiskAmount(totalAmount)
//                .build();
//    }
//
//    public static void main(String[] args) throws Exception {
//        String host = "36.50.135.242";
//        int port = 2240;
//
//        String msv = "B21DCDT104";
//        String qcode = "m6ItuXgP";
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
//            // b. Lấy batch giao dịch từ transaction_risk_batch
//            List<TransactionRecord> transactions =
//                    res.getTransactionRiskBatch().getTransactionsList();
//
//            // c, d. Xử lý giao dịch cần review
//            TransactionRiskAnswer answer = solve(transactions);
//
//            System.out.println("answer = " + answer);
//
//            // d. Gọi TypedJudgeService.SubmitTyped
//            TypedSubmitRequest submitReq = TypedSubmitRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .setRequestId(requestId)
//                    .setTransactionRiskAnswer(answer)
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
Mot dich vu gRPC TypedJudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan voi du lieu co cau truc qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi TypedJudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi cong 2240 va goi TypedJudgeService.RequestTyped voi ma sinh vien va alias runtime duoc giao.

b. Server tra ve request_id va batch giao dich, moi giao dich gom cac truong: transaction_id, amount, currency, country, chargeback_count, new_device.

c. Mot giao dich can duoc review neu thoa man it nhat mot trong cac dieu kien sau:

* amount >= 5000
* chargeback_count >= 2
* new_device = true va country khac VN

d. Goi TypedJudgeService.SubmitTyped voi answer gom:

* high_risk_transaction_ids: danh sach transaction_id cua cac giao dich rui ro cao theo dung thu tu ban dau
* review_count: so luong giao dich can review (bang do dai cua high_risk_transaction_ids)
* total_high_risk_amount: tong amount cua cac giao dich rui ro cao, lam tron den 2 chu so thap phan

e. Khong sap xep lai danh sach giao dich rui ro cao.

 */