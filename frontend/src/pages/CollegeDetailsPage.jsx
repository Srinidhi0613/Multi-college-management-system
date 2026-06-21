import { useCallback, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import {
  FiArrowLeft,
  FiUsers,
  FiUserCheck,
  FiLayers,
  FiBookOpen,
  FiTrendingUp,
  FiAward,
  FiMail,
  FiPhone,
  FiMapPin,
  FiGlobe,
  FiCalendar,
} from 'react-icons/fi';
import collegeService from '../services/collegeService';
import useFetch from '../hooks/useFetch';
import Loader from '../components/common/Loader';
import StatCard from '../components/common/StatCard';
import StatusBadge from '../components/common/StatusBadge';
import BarChart from '../components/charts/BarChart';
import DoughnutChart from '../components/charts/DoughnutChart';
import LineChart from '../components/charts/LineChart';
import RecentActivityList from '../components/tables/RecentActivityList';
import { formatDate, formatNumber } from '../utils/formatters';

const TABS = [
  { key: 'overview', label: 'Overview' },
  { key: 'departments', label: 'Departments' },
];

export default function CollegeDetailsPage() {
  const { id } = useParams();
  const [activeTab, setActiveTab] = useState('overview');

  const fetcher = useCallback(() => collegeService.getDashboard(id), [id]);
  const { data, loading } = useFetch(fetcher, [id]);

  if (loading) return <Loader fullPage label="Loading college dashboard…" />;
  if (!data) return null;

  const { college } = data;

  const deptStudentLabels = Object.keys(data.studentsByDepartment || {});
  const deptStudentValues = Object.values(data.studentsByDepartment || {});
  const genderLabels = Object.keys(data.genderDistribution || {});
  const genderValues = Object.values(data.genderDistribution || {});
  const gradeLabels = Object.keys(data.gradeDistribution || {});
  const gradeValues = Object.values(data.gradeDistribution || {});
  const trendLabels = Object.keys(data.attendanceTrend || {});
  const trendValues = Object.values(data.attendanceTrend || {});

  return (
    <div>
      <Link to="/colleges" className="breadcrumbs">
        <FiArrowLeft size={14} /> Back to Colleges
      </Link>

      <div className="card" style={{ marginBottom: 24 }}>
        <div className="flex items-center justify-between" style={{ flexWrap: 'wrap', gap: 16 }}>
          <div className="flex items-center gap-16">
            <div
              className="stat-card-icon icon-bg-indigo"
              style={{ width: 64, height: 64, fontSize: '1.6rem', borderRadius: 16 }}
            >
              <FiBookOpen />
            </div>
            <div>
              <div className="flex items-center gap-8">
                <h1 className="page-title" style={{ fontSize: '1.3rem' }}>{college.name}</h1>
                <StatusBadge status={college.status} />
              </div>
              <p className="text-muted" style={{ fontSize: '0.84rem', marginTop: 4 }}>
                {college.collegeCode} {college.accreditation ? `• ${college.accreditation}` : ''}
              </p>
            </div>
          </div>
          <div className="flex flex-col gap-8" style={{ fontSize: '0.82rem' }}>
            {college.principalName && (
              <span className="flex items-center gap-8 text-secondary"><FiUserCheck size={14} /> Principal: {college.principalName}</span>
            )}
            {college.email && (
              <span className="flex items-center gap-8 text-secondary"><FiMail size={14} /> {college.email}</span>
            )}
            {college.phone && (
              <span className="flex items-center gap-8 text-secondary"><FiPhone size={14} /> {college.phone}</span>
            )}
          </div>
          <div className="flex flex-col gap-8" style={{ fontSize: '0.82rem' }}>
            {(college.city || college.state) && (
              <span className="flex items-center gap-8 text-secondary">
                <FiMapPin size={14} /> {[college.city, college.state, college.country].filter(Boolean).join(', ')}
              </span>
            )}
            {college.website && (
              <span className="flex items-center gap-8 text-secondary"><FiGlobe size={14} /> {college.website}</span>
            )}
            {college.establishedDate && (
              <span className="flex items-center gap-8 text-secondary">
                <FiCalendar size={14} /> Established {formatDate(college.establishedDate)}
              </span>
            )}
          </div>
        </div>
      </div>

      <div className="stat-grid">
        <StatCard icon={<FiLayers />} iconBg="icon-bg-indigo" label="Departments" value={data.totalDepartments} />
        <StatCard icon={<FiUsers />} iconBg="icon-bg-green" label="Students" value={data.totalStudents} />
        <StatCard icon={<FiUserCheck />} iconBg="icon-bg-amber" label="Faculty" value={data.totalFaculty} />
        <StatCard icon={<FiBookOpen />} iconBg="icon-bg-cyan" label="Courses" value={data.totalCourses} />
        <StatCard icon={<FiTrendingUp />} iconBg="icon-bg-green" label="Attendance" value={data.attendancePercentage} suffix="%" />
        <StatCard icon={<FiAward />} iconBg="icon-bg-indigo" label="Pass Rate" value={data.passPercentage} suffix="%" />
      </div>

      <div className="flex gap-8" style={{ marginBottom: 20, borderBottom: '1px solid var(--border-color)' }}>
        {TABS.map((tab) => (
          <button
            key={tab.key}
            onClick={() => setActiveTab(tab.key)}
            className="btn btn-ghost"
            style={{
              borderRadius: 0,
              borderBottom: activeTab === tab.key ? '2px solid var(--color-primary)' : '2px solid transparent',
              color: activeTab === tab.key ? 'var(--color-primary)' : 'var(--text-secondary)',
            }}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {activeTab === 'overview' && (
        <>
          <div className="grid-2col">
            <div className="card">
              <div className="card-header">
                <span className="card-title">Students by Department</span>
              </div>
              {deptStudentLabels.length ? (
                <BarChart labels={deptStudentLabels} data={deptStudentValues} label="Students" />
              ) : (
                <p className="text-muted">No student data available yet.</p>
              )}
            </div>
            <div className="card">
              <div className="card-header">
                <span className="card-title">Gender Distribution</span>
              </div>
              {genderLabels.length ? (
                <DoughnutChart labels={genderLabels} data={genderValues} />
              ) : (
                <p className="text-muted">No data available yet.</p>
              )}
            </div>
          </div>

          <div className="grid-2col" style={{ marginTop: 24 }}>
            <div className="card">
              <div className="card-header">
                <span className="card-title">Attendance Trend</span>
              </div>
              {trendLabels.length ? (
                <LineChart labels={trendLabels} data={trendValues} label="Attendance %" />
              ) : (
                <p className="text-muted">No attendance records yet.</p>
              )}
            </div>
            <div className="card">
              <div className="card-header">
                <span className="card-title">Grade Distribution</span>
              </div>
              {gradeLabels.length ? (
                <DoughnutChart labels={gradeLabels} data={gradeValues} />
              ) : (
                <p className="text-muted">No result data available yet.</p>
              )}
            </div>
          </div>

          <div className="card" style={{ marginTop: 24 }}>
            <div className="card-header">
              <span className="card-title">Recent Activity</span>
            </div>
            <RecentActivityList activities={data.recentActivities} />
          </div>
        </>
      )}

      {activeTab === 'departments' && (
        <div className="table-wrapper">
          <div className="table-scroll">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Department</th>
                  <th>Code</th>
                  <th>HOD</th>
                  <th>Students</th>
                  <th>Faculty</th>
                  <th>Courses</th>
                  <th>Established</th>
                </tr>
              </thead>
              <tbody>
                {(data.departments || []).map((dept) => (
                  <tr key={dept.id}>
                    <td className="fw-600">{dept.name}</td>
                    <td>{dept.departmentCode}</td>
                    <td>{dept.hodName || '—'}</td>
                    <td>{formatNumber(dept.studentCount)}</td>
                    <td>{formatNumber(dept.facultyCount)}</td>
                    <td>{formatNumber(dept.courseCount)}</td>
                    <td>{dept.establishedYear || '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
