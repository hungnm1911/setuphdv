package com.mycompany.huong_dich_vu;

import GRPC.*;
import io.grpc.*;
import java.util.*;

public class gobject2_tu_sap_xep {
    static double round2(double x) {
        return Math.round(x * 100.0) / 100.0;
    }

    static EnrollmentAnswer solve(EnrollmentData data) {
        List<String> completedCourses = data.getCompletedCoursesList();
        List<String> requiredCourses = data.getRequiredCoursesList();

        double gpa = data.getGpa();
        double minGpa = data.getMinGpa();

        Set<String> completedSet = new HashSet<>(completedCourses);

        List<String> missingCourses = new ArrayList<>();

        for (String course : requiredCourses) {
            if (!completedSet.contains(course)) {
                missingCourses.add(course);
            }
        }

        Collections.sort(missingCourses);

        double gpaGap = Math.max(0, minGpa - gpa);
        gpaGap = round2(gpaGap);

        boolean eligible = missingCourses.isEmpty() && gpaGap == 0;

        return EnrollmentAnswer.newBuilder()
                .setEligible(eligible)
                .addAllMissingCourses(missingCourses)
                .setGpaGap(gpaGap)
                .build();
    }

    public static void main(String[] args) throws Exception {
        String host = "36.50.135.242";
        int port = 2240;

        String msv = "B21DCDT104";
        String qcode = "QA6ONNn7";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();

        try {
            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
                    TypedJudgeServiceGrpc.newBlockingStub(channel);

            // a. Gọi TypedJudgeService.RequestTyped
            TypedJudgeRequest req = TypedJudgeRequest.newBuilder()
                    .setStudentCode(msv)
                    .setQuestionAlias(qcode)
                    .build();

            TypedJudgeResponse res = stub.requestTyped(req);

            String requestId = res.getRequestId();

            System.out.println("requestId = " + requestId);
            System.out.println("response = " + res);

            // b. Lấy enrollment data
            EnrollmentData data = res.getEnrollment();

            // c, d. Tính missing_courses, gpa_gap, eligible
            EnrollmentAnswer answer = solve(data);

            System.out.println("answer = " + answer);

            // e. SubmitTyped với enrollment_answer
            TypedSubmitRequest submitReq = TypedSubmitRequest.newBuilder()
                    .setStudentCode(msv)
                    .setQuestionAlias(qcode)
                    .setRequestId(requestId)
                    .setEnrollmentAnswer(answer)
                    .build();

            TypedSubmitResponse submitRes = stub.submitTyped(submitReq);

            System.out.println("submit status = " + submitRes.getStatus());
            System.out.println("submit message = " + submitRes.getMessage());

        } finally {
            channel.shutdown();
        }
    }
}

/*
Noi dung

Mot dich vu gRPC JudgeService duoc trien khai tren server tai <Exam_IP>:2240 de xu ly cac bai toan ve chuoi va ky tu qua Protocol Buffers.

Yeu cau: Viet chuong trinh tai may tram (gRPC client, plaintext, khong TLS) de giao tiep voi JudgeService va thuc hien cac cong viec sau.

a. Tao gRPC client plaintext toi cong 2240 va goi JudgeService.Request voi ma sinh vien va alias runtime duoc giao.

b. Server tra ve request_id va data la chuoi cac tu phan tach bang dau phay.

c. Tach danh sach tu va sap xep theo thu tu tu dien khong phan biet hoa thuong.

d. Goi JudgeService.Submit voi answer la cac tu da sap xep, noi bang dau phay.

e. Vi du: data="banana,apple,cherry" thi answer="apple,banana,cherry".
*/