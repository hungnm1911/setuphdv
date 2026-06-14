package com.mycompany.huong_dich_vu;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class gchar3 {
//
//    static TextBatchAnswer solve(TextBatchData data) {
//        List<String> labels = Arrays.asList("account", "payment", "refund", "shipping");
//
//        Map<String, Integer> counts = new TreeMap<>();
//
//        for (String label : labels) {
//            counts.put(label, 0);
//        }
//
//        for (String entry : data.getEntriesList()) {
//            String lowerEntry = entry.toLowerCase();
//
//            for (String label : labels) {
//                if (lowerEntry.contains(label)) {
//                    counts.put(label, counts.get(label) + 1);
//                }
//            }
//        }
//
//        TextBatchAnswer.Builder answerBuilder = TextBatchAnswer.newBuilder();
//
//        for (String label : labels) {
//            int count = counts.get(label);
//
//            if (count > 0) {
//                answerBuilder.addValues(label);
//                answerBuilder.putCounts(label, count);
//            }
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
//        String qcode = "p4Wl1MCM";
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
//            // b. Lấy text_batch
//            TextBatchData data = res.getTextBatch();
//
//            // c, d. Đếm nhãn và tạo answer
//            TextBatchAnswer answer = solve(data);
//
//            System.out.println("answer = " + answer);
//
//            // d. SubmitTyped với text_batch_answer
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