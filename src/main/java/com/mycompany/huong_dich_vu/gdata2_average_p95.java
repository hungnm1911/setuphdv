package com.mycompany.huong_dich_vu;

public class gdata2_average_p95 {
//
//    static double round2(double x) {
//        return Math.round(x * 100.0) / 100.0;
//    }
//
//    static SensorTelemetryAnswer solve(SensorTelemetryData data) {
//        List<SensorReading> readings = data.getReadingsList();
//        double threshold = data.getThreshold();
//
//        double sum = 0;
//        int anomalyCount = 0;
//        List<Double> values = new ArrayList<>();
//
//        for (SensorReading r : readings) {
//            double value = r.getValue();
//
//            sum += value;
//            values.add(value);
//
//            if (value > threshold) {
//                anomalyCount++;
//            }
//        }
//
//        int n = values.size();
//
//        double average = sum / n;
//
//        Collections.sort(values);
//
//        int p95Index = (int) Math.ceil(n * 0.95) - 1;
//        double p95 = values.get(p95Index);
//
//        return SensorTelemetryAnswer.newBuilder()
//                .setAverage(round2(average))
//                .setP95(round2(p95))
//                .setAnomalyCount(anomalyCount)
//                .build();
//    }
//
//    public static void main(String[] args) throws Exception {
//        String host = "36.50.135.242";
//        int port = 2240;
//
//        String msv = "B21DCDT104";
//        String qcode = "iL9piCKg";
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
//            // b. Lấy telemetry data
//            SensorTelemetryData data = res.getSensorTelemetry();
//
//            // c. Tính average, p95, anomaly_count
//            SensorTelemetryAnswer answer = solve(data);
//
//            System.out.println("answer = " + answer);
//
//            // d. Gọi TypedJudgeService.SubmitTyped
//            TypedSubmitRequest submitReq = TypedSubmitRequest.newBuilder()
//                    .setStudentCode(msv)
//                    .setQuestionAlias(qcode)
//                    .setRequestId(requestId)
//                    .setSensorTelemetryAnswer(answer)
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

b. Server tra ve request_id va du lieu telemetry gom threshold va danh sach readings, moi reading co sensor_id, timestamp, value.

c. Tinh average cua tat ca value, p95 la phan tu tai vi tri ceil(n * 0.95) - 1 sau khi sap xep tang dan, va anomaly_count la so reading co value > threshold.

d. Goi TypedJudgeService.SubmitTyped voi average, p95, anomaly_count. Cac gia tri so thuc duoc lam tron den 2 chu so thap phan.

e. Tinh toan tren toan bo danh sach server tra ve, khong bo qua phan tu dau tien hoac phan tu cuoi cung.

 */