import React from 'react';
import { Login } from '../pages/Login';

// Instructor Pages
import { InstructorDashboard } from '../pages/instructor/Dashboard';
import { CreateBatch } from '../pages/instructor/CreateBatch';
import { AddStudent } from '../pages/instructor/AddStudent';
import { QuestionBank } from '../pages/instructor/QuestionBank';
import { AssignmentCreate } from '../pages/instructor/AssignmentCreate';
import { AssessmentCreate } from '../pages/instructor/AssessmentCreate';
import { SubmissionsReview } from '../pages/instructor/SubmissionsReview';

// Student Pages
import { StudentDashboard } from '../pages/student/Dashboard';
import { StudentAssignments } from '../pages/student/Assignments';
import { AssignmentAttempt } from '../pages/student/AssignmentAttempt';
import { StudentAssessments } from '../pages/student/Assessments';
import { AssessmentAttempt } from '../pages/student/AssessmentAttempt';
import { StudentProfile } from '../pages/student/Profile';

import { ProtectedRoute } from '../auth/ProtectedRoute';

export const AppRoutes = () => {
  const path = window.location.pathname;

  if (path === '/login' || path === '/') {
    return <Login />;
  }

  // Instructor Routes
  if (path === '/instructor') return <ProtectedRoute allowedRole="INSTRUCTOR"><InstructorDashboard /></ProtectedRoute>;
  if (path === '/instructor/batches') return <ProtectedRoute allowedRole="INSTRUCTOR"><CreateBatch /></ProtectedRoute>;
  if (path === '/instructor/students') return <ProtectedRoute allowedRole="INSTRUCTOR"><AddStudent /></ProtectedRoute>;
  if (path === '/instructor/questions') return <ProtectedRoute allowedRole="INSTRUCTOR"><QuestionBank /></ProtectedRoute>;
  if (path === '/instructor/assignments/create') return <ProtectedRoute allowedRole="INSTRUCTOR"><AssignmentCreate /></ProtectedRoute>;
  if (path === '/instructor/assessments/create') return <ProtectedRoute allowedRole="INSTRUCTOR"><AssessmentCreate /></ProtectedRoute>;
  if (path === '/instructor/submissions') return <ProtectedRoute allowedRole="INSTRUCTOR"><SubmissionsReview /></ProtectedRoute>;

  // Student Routes
  if (path === '/student') return <ProtectedRoute allowedRole="STUDENT"><StudentDashboard /></ProtectedRoute>;
  if (path === '/student/assignments') return <ProtectedRoute allowedRole="STUDENT"><StudentAssignments /></ProtectedRoute>;
  if (path.startsWith('/student/assignments/')) return <ProtectedRoute allowedRole="STUDENT"><AssignmentAttempt /></ProtectedRoute>;
  if (path === '/student/assessments') return <ProtectedRoute allowedRole="STUDENT"><StudentAssessments /></ProtectedRoute>;
  if (path.startsWith('/student/assessments/')) return <ProtectedRoute allowedRole="STUDENT"><AssessmentAttempt /></ProtectedRoute>;
  if (path === '/student/profile') return <ProtectedRoute allowedRole="STUDENT"><StudentProfile /></ProtectedRoute>;

  return <Login />;
};
