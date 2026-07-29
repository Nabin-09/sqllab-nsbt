import axiosClient from './axiosClient';

export const studentApi = {
  getAssignments: () => axiosClient.get('/student/assignments'),
  getAssignmentDetails: (id) => axiosClient.get(`/student/assignments/${id}`),
  submitAssignment: (id, payload) => axiosClient.post(`/student/assignments/${id}/submit`, payload),

  getAssessments: () => axiosClient.get('/student/assessments'),
  startAssessment: (id) => axiosClient.post(`/student/assessments/${id}/start`),
  submitAssessment: (id, payload) => axiosClient.post(`/student/assessments/${id}/submit`, payload),

  getProfile: () => axiosClient.get('/student/profile'),
};
