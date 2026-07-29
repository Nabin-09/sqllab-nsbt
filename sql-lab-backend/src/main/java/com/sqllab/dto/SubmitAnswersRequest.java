package com.sqllab.dto;

import java.util.List;

public class SubmitAnswersRequest {

    public static class AnswerSubmissionItem {
        private Long questionId;
        private Long mcqOptionId;
        private String studentQuery;

        public AnswerSubmissionItem() {}

        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }

        public Long getMcqOptionId() { return mcqOptionId; }
        public void setMcqOptionId(Long mcqOptionId) { this.mcqOptionId = mcqOptionId; }

        public String getStudentQuery() { return studentQuery; }
        public void setStudentQuery(String studentQuery) { this.studentQuery = studentQuery; }
    }

    private List<AnswerSubmissionItem> answers;
    private String pdfPath;

    public SubmitAnswersRequest() {}

    public List<AnswerSubmissionItem> getAnswers() { return answers; }
    public void setAnswers(List<AnswerSubmissionItem> answers) { this.answers = answers; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }
}
