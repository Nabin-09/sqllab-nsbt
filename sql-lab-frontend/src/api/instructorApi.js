import axiosClient from './axiosClient';

export const instructorApi = {
  // Students & Batches
  addStudent: (data) => axiosClient.post('/instructor/students', data),
  bulkUploadStudents: (formData) => axiosClient.post('/instructor/students/bulk-upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  getStudents: (batchId) => axiosClient.get('/instructor/students', { params: { batchId } }),
  reassignBatch: (studentId, batchId) => axiosClient.put(`/instructor/students/${studentId}/batch`, { batchId }),
  
  createBatch: (batchName) => axiosClient.post('/instructor/batches', { batchName }),
  getBatches: () => axiosClient.get('/instructor/batches'),
  updateBatch: (batchId, batchName) => axiosClient.put(`/instructor/batches/${batchId}`, { batchName }),

  // Question Bank
  createDemoTableSet: (data) => axiosClient.post('/instructor/demo-tables', data),
  getDemoTableSets: () => axiosClient.get('/instructor/demo-tables'),
  createQuestion: (data) => axiosClient.post('/instructor/questions', data),
  getQuestions: (params) => axiosClient.get('/instructor/questions', { params }),
  deleteQuestion: (id) => axiosClient.delete(`/instructor/questions/${id}`),

  // Assignments
  createAssignment: (data) => axiosClient.post('/instructor/assignments', data),
  getAssignmentSubmissions: (id) => axiosClient.get(`/instructor/assignments/${id}/submissions`),
  overrideAssignmentScore: (answerId, newScore, reason) =>
    axiosClient.patch(`/instructor/assignments/answers/${answerId}/score`, { newScore, reason }),

  // Assessments
  createAssessment: (data) => axiosClient.post('/instructor/assessments', data),
  getAssessmentSubmissions: (id) => axiosClient.get(`/instructor/assessments/${id}/submissions`),
  overrideAssessmentScore: (answerId, newScore, reason) =>
    axiosClient.patch(`/instructor/assessments/answers/${answerId}/score`, { newScore, reason }),

  getProfile: () => axiosClient.get('/instructor/profile'),
};
