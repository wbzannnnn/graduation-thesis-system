package com.thesis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thesis.Entity.*;
import com.thesis.Repository.*;
import com.thesis.service.ProjectApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentProgressTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired SelectionRepository selections;
    @Autowired ProgressRecordRepository records;
    @Autowired ProgressAttachmentRepository attachments;
    @Autowired ProjectApplicationService applications;

    private User student;
    private User teacher;
    private Project project;
    private String token;
    private static final byte[] PDF = "%PDF-1.7\n%%EOF\n".getBytes();

    @BeforeEach
    void setup() throws Exception {
        student = user("s1", "STUDENT");
        teacher = user("t1", "TEACHER");
        project = new Project();
        project.setTeacherId(teacher.getId());
        project.setTitle("测试题目");
        project.setStatus("APPROVED");
        projects.save(project);
        token = login(student);
    }

    private User user(String name, String role) {
        User user = new User();
        user.setName(name);
        user.setUsername(name);
        user.setPassword("test-only");
        user.setRole(role);
        return users.save(user);
    }

    private String login(User user) throws Exception {
        String body = mvc.perform(post("/api/users/login").contentType("application/json")
                .content(mapper.writeValueAsBytes(Map.of("username", user.getUsername(), "password", "test-only"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + mapper.readTree(body).get("token").asText();
    }

    private ProjectApplication apply(User user) {
        ProjectApplication application = new ProjectApplication();
        application.setStudentId(user.getId());
        application.setProjectId(project.getId());
        return applications.submitApplication(application);
    }

    private void approve(User user) {
        applications.reviewApplication(apply(user).getId(), "APPROVED", "通过", teacher.getId());
    }

    private ResultActions info(User user, String authorization) throws Exception {
        return mvc.perform(get("/api/progress/student/info").param("studentId", user.getId().toString())
                .header("Authorization", authorization));
    }

    private ResultActions upload(String fileName, byte[] bytes) throws Exception {
        return mvc.perform(multipart("/api/progress/upload")
                .file(new MockMultipartFile("file", fileName, "application/pdf", bytes))
                .header("Authorization", token));
    }

    private String uploadPdf() throws Exception {
        String response = upload("进度.pdf", PDF).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String ref = mapper.readTree(response).get("fileUrl").asText();
        assertThat(ref).startsWith("urn:uuid:").doesNotContain("进度.pdf");
        return ref;
    }

    private ResultActions submit(int step, String ref) throws Exception {
        return mvc.perform(post("/api/progress/student/submit").contentType("application/json")
                .header("Authorization", token).content(mapper.writeValueAsBytes(Map.of(
                        "step", step, "studentId", student.getId().toString(), "topicId", project.getId().toString(),
                        "title", "阶段材料标题", "description", "本次提交的材料包括文献综述、开题报告以及附录材料。", "fileUrl", ref))));
    }

    private void review(boolean approved) throws Exception {
        Selection selection = selections.findByStudentId(student.getId()).orElseThrow();
        ProgressRecord latest = records.findFirstBySelectionIdOrderByCreatedAtDescIdDesc(selection.getId());
        assertThat(latest.getCreatedBy()).isEqualTo(student.getId());
        assertThat(latest.getIsApproved()).isNull();
        mvc.perform(put("/api/progress-records/{id}/review", latest.getId())
                        .param("isApproved", Boolean.toString(approved)).param("feedback", "评语")
                        .param("reviewerId", teacher.getId().toString()))
                .andExpect(status().isOk());
    }

    @Test
    void approvedApplicationCreatesOneSelectionAndAdvancesAfterReview() throws Exception {
        approve(student);
        info(student, token).andExpect(status().isOk()).andExpect(jsonPath("$.currentStep").value(1));
        assertThat(selections.count()).isZero();
        for (int step = 1; step <= 4; step++) {
            String ref = uploadPdf();
            submit(step, ref).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("待审核"));
            submit(step, ref).andExpect(status().isConflict());
            review(true);
            info(student, token).andExpect(jsonPath("$.currentStep").value(Math.min(step + 1, 4)))
                    .andExpect(jsonPath("$.completed").value(step == 4))
                    .andExpect(jsonPath("$.reviewComment").value("评语"));
        }
        assertThat(selections.count()).isOne();
        assertThat(records.count()).isEqualTo(4);
        assertThat(attachments.count()).isEqualTo(4);
        upload("final.pdf", PDF).andExpect(status().isConflict());
    }

    @Test
    void rejectedSubmissionRequiresANewUploadAtSameStage() throws Exception {
        approve(student);
        String ref = uploadPdf();
        submit(1, ref).andExpect(status().isOk());
        review(false);
        info(student, token).andExpect(jsonPath("$.status").value("需修改"))
                .andExpect(jsonPath("$.currentStep").value(1));
        submit(1, ref).andExpect(status().isBadRequest());
        submit(1, uploadPdf()).andExpect(status().isOk());
        assertThat(records.count()).isEqualTo(2);
    }

    @Test
    void pendingOrRejectedApplicationDoesNotEnableSubmissions() throws Exception {
        ProjectApplication application = apply(student);
        info(student, token).andExpect(status().isNoContent());
        upload("a.pdf", PDF).andExpect(status().isConflict());
        applications.reviewApplication(application.getId(), "REJECTED", "", teacher.getId());
        info(student, token).andExpect(status().isNoContent());
        submit(1, "unknown").andExpect(status().isConflict());
    }

    @Test
    void checksAccessAgainstLoginAndAccountStatus() throws Exception {
        info(student, "Bearer invalid").andExpect(status().isUnauthorized());
        info(student, login(teacher)).andExpect(status().isForbidden());
        info(teacher, token).andExpect(status().isForbidden());
        mvc.perform(get("/api/progress/student/info").param("studentId", student.getId().toString())
                .header("Authorization", token).with(r -> { r.setRemoteAddr("192.0.2.1"); return r; }))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users/{id}", student.getId())).andExpect(jsonPath("$.password").doesNotExist());
        student.setIsEnabled(false);
        info(student, token).andExpect(status().isForbidden());
        upload("a.pdf", PDF).andExpect(status().isForbidden());
    }

    @Test
    void rejectsPathsFalseExtensionsAndOversizedFiles() throws Exception {
        approve(student);
        upload("../a.pdf", PDF).andExpect(status().isBadRequest());
        upload("..\\a.pdf", PDF).andExpect(status().isBadRequest());
        upload("a.exe", PDF).andExpect(status().isBadRequest());
        upload("a.docx", PDF).andExpect(status().isBadRequest());
        upload("a.pdf", new byte[0]).andExpect(status().isBadRequest());
        upload("a.pdf", new byte[10 * 1024 * 1024 + 1]).andExpect(status().isPayloadTooLarge());
        assertThat(attachments.count()).isZero();
    }

    @Test
    void draftsAreScopedToOwnerAndCannotBeReplacedWithUrls() throws Exception {
        approve(student);
        String previous = uploadPdf();
        String ref = uploadPdf();
        assertThat(attachments.count()).isOne();
        submit(1, previous).andExpect(status().isBadRequest());
        submit(2, ref).andExpect(status().isConflict());
        submit(1, "https://example.invalid/draft.pdf").andExpect(status().isBadRequest());
        student = user("s2", "STUDENT");
        approve(student);
        token = login(student);
        submit(1, ref).andExpect(status().isBadRequest());
        assertThat(records.count()).isZero();
        assertThat(selections.count()).isZero();
    }
}
