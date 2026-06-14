package com.mycompany.huong_dich_vu;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class gdata1_tinh_tong {

    static String tinhTong(String data) {
        String[] arr = data.split(",");

        int sum = 0;

        for (String s : arr) {
            sum += Integer.parseInt(s.trim());
        }

        return String.valueOf(sum);
    }

    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2240;

        String msv = "B21DCDT104";
        String qcode = "HjQwdt2L";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();

        JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                JudgeServiceGrpc.newBlockingStub(channel);

        // a. Gọi JudgeService.Request
        JudgeRequest req = JudgeRequest.newBuilder()
                .setStudentCode(msv)
                .setQuestionAlias(qcode)
                .build();

        JudgeResponse res = stub.request(req);

        String requestId = res.getRequestId();
        String data = res.getData();

        System.out.println("requestId = " + requestId);
        System.out.println("data = " + data);

        // c. Tách data và tính tổng
        String answer = tinhTong(data);

        System.out.println("answer = " + answer);

        // d. Gọi JudgeService.Submit
        SubmitRequest submitReq = SubmitRequest.newBuilder()
                .setStudentCode(msv)
                .setQuestionAlias(qcode)
                .setRequestId(requestId)
                .setAnswer(answer)
                .build();

        SubmitResponse submitRes = stub.submit(submitReq);

        System.out.println("submit response = " + submitRes);

        channel.shutdown();
    }
}

/*
Mot dich vu gRPC JudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan voi du lieu nguyen thuy qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi JudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi server tren cong 2240 va goi JudgeService.Request voi student_code la ma sinh vien va question_alias la alias runtime duoc giao.

b. Server tra ve request_id va data la chuoi so nguyen phan tach bang dau phay.

c. Tach data thanh cac so nguyen va tinh tong.

d. Goi JudgeService.Submit voi dung student_code, question_alias, request_id va answer la tong duoi dang chuoi.

e. Vi du: data="1,2,3,4" thi answer="10".
 */