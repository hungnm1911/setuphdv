package com.mycompany.huong_dich_vu;

public class gchar2_severity {
//
//    static TextBatchAnswer solve(TextBatchData data) {
//        Map<String, Integer> counts = new LinkedHashMap<>();
//
//        String firstCode = null;
//        Pattern codePattern = Pattern.compile("code=([^\\s,;]+)");
//
//        for (String entry : data.getEntriesList()) {
//            String line = entry.trim();
//
//            // c. Đếm severity đầu dòng: INFO, WARN, ERROR...
//            String[] parts = line.split("\\s+", 2);
//            if (parts.length > 0) {
//                String severity = parts[0];
//
//                counts.put(severity, counts.getOrDefault(severity, 0) + 1);
//            }
//
//            // d. Tìm mã lỗi đầu tiên theo mẫu code=....
//            if (firstCode == null) {
//                Matcher matcher = codePattern.matcher(line);
//                if (matcher.find()) {
//                    firstCode = matcher.group(1);
//                }
//            }
//        }
//
//        TextBatchAnswer.Builder answerBuilder = TextBatchAnswer.newBuilder();
//
//        // counts là map severity -> số dòng
//        for (Map.Entry<String, Integer> e : counts.entrySet()) {
//            answerBuilder.putCounts(e.getKey(), e.getValue());
//        }
//
//        // values chỉ chứa mã lỗi đầu tiên
//        if (firstCode != null) {
//            answerBuilder.addValues(firstCode);
//        }
//
//        return answerBuilder.build();
//    }
//
//    public static void main(String[] args) throws Exception {
//        String host = "36.50.135.242";
//        int port = 2240;
//
//        String msv = "B21DCDT104";
//        String qcode = "kzoQGPg8";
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
//            // b. Lấy text batch
//            TextBatchData data = res.getTextBatch();
//
//            // c, d, e. Xử lý counts và values
//            TextBatchAnswer answer = solve(data);
//
//            System.out.println("answer = " + answer);
//
//            // e. SubmitTyped
//            TypedSubmitRequest submitReq = TypedSubmitRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .setRequestId(requestId)
//                    .setTextBatchAnswer(answer)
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
Mot dich vu gRPC TypedJudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan ve chuoi va ky tu co cau truc qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi TypedJudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi cong 2240 va goi TypedJudgeService.RequestTyped voi ma sinh vien va alias runtime duoc giao.

b. Server tra ve request_id va text batch o che do severity_counts, gom danh sach dong log trong entries.

c. Dem so dong theo severity dau dong, vi du INFO, WARN, ERROR.

d. Tim ma loi dau tien xuat hien trong danh sach theo mau code=....

e. Goi TypedJudgeService.SubmitTyped voi counts la so dong theo severity va values chi chua ma loi dau tien.
*/