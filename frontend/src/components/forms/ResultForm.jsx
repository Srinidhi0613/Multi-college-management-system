import { useEffect, useState } from 'react';
import { TextField, SelectField } from './FormFields';
import { validateRequired } from '../../utils/validation';
import collegeService from '../../services/collegeService';

const EXAM_TYPE_OPTIONS = [
  { value: 'FINAL', label: 'Final' },
  { value: 'MIDTERM', label: 'Midterm' },
  { value: 'QUIZ', label: 'Quiz' },
];

const EMPTY_FORM = {
  studentId: '',
  courseId: '',
  semester: '',
  marksObtained: '',
  maxMarks: '100',
  examType: 'FINAL',
};

export default function ResultForm({ initialValues, collegeId, onSubmit, onCancel, submitting }) {
  const [values, setValues] = useState({ ...EMPTY_FORM, ...initialValues });
  const [errors, setErrors] = useState({});
  const [students, setStudents] = useState([]);
  const [courses, setCourses] = useState([]);

  useEffect(() => {
    if (!collegeId) return;
    collegeService.getStudents(collegeId, { size: 200 }).then((res) => setStudents(res.data?.content || []));
    collegeService.getCourses(collegeId).then((res) => setCourses(res.data || []));
  }, [collegeId]);

  const handleChange = (name, value) => {
    setValues((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: undefined }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const requiredErrors = validateRequired(values, ['studentId', 'courseId', 'semester']);
    if (Object.keys(requiredErrors).length > 0) {
      setErrors(requiredErrors);
      return;
    }
    onSubmit({
      ...values,
      studentId: Number(values.studentId),
      courseId: Number(values.courseId),
      marksObtained: values.marksObtained !== '' ? Number(values.marksObtained) : null,
      maxMarks: values.maxMarks !== '' ? Number(values.maxMarks) : 100,
    });
  };

  const studentOptions = students.map((s) => ({ value: s.id, label: `${s.fullName} (${s.rollNumber})` }));
  const courseOptions = courses.map((c) => ({ value: c.id, label: `${c.courseName} (${c.courseCode})` }));

  return (
    <form id="result-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <SelectField label="Student" name="studentId" value={values.studentId} onChange={handleChange} error={errors.studentId} required options={studentOptions} fullWidth />
        <SelectField label="Course" name="courseId" value={values.courseId} onChange={handleChange} error={errors.courseId} required options={courseOptions} fullWidth />
        <TextField label="Semester" name="semester" value={values.semester} onChange={handleChange} error={errors.semester} required placeholder="e.g. 3" />
        <SelectField label="Exam Type" name="examType" value={values.examType} onChange={handleChange} options={EXAM_TYPE_OPTIONS} />
        <TextField label="Marks Obtained" name="marksObtained" type="number" value={values.marksObtained} onChange={handleChange} placeholder="e.g. 85" />
        <TextField label="Max Marks" name="maxMarks" type="number" value={values.maxMarks} onChange={handleChange} placeholder="100" />
      </div>
      <p className="text-muted" style={{ fontSize: '0.78rem', marginTop: 8 }}>
        Grade, grade point, and pass/fail status are computed automatically from the marks.
      </p>

      <div className="modal-footer" style={{ padding: '20px 0 0', borderTop: 'none' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={submitting}>
          Cancel
        </button>
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save Result'}
        </button>
      </div>
    </form>
  );
}
