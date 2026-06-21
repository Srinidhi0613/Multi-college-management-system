import { useCallback } from 'react';
import { Link } from 'react-router-dom';
import { FiBookOpen, FiLayers, FiUsers, FiUserCheck, FiTrendingUp, FiAward, FiArrowRight } from 'react-icons/fi';
import dashboardService from '../services/dashboardService';
import useFetch from '../hooks/useFetch';
import Loader from '../components/common/Loader';
import StatCard from '../components/common/StatCard';
import BarChart from '../components/charts/BarChart';
import DoughnutChart from '../components/charts/DoughnutChart';
import RecentActivityList from '../components/tables/RecentActivityList';
import { formatNumber } from '../utils/formatters';

export default function DashboardPage() {
  const fetcher = useCallback(() => dashboardService.getGlobalDashboard(), []);
  const { data, loading } = useFetch(fetcher, []);

  if (loading) return <Loader fullPage label="Loading dashboard…" />;
  if (!data) return null;

  const studentLabels = Object.keys(data.studentsPerCollege || {});
  const studentValues = Object.values(data.studentsPerCollege || {});
  const facultyLabels = Object.keys(data.facultyPerCollege || {});
  const facultyValues = Object.values(data.facultyPerCollege || {});

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Welcome back, Admin 👋</h1>
          <p className="page-subtitle">Here's what's happening across your colleges today.</p>
        </div>
        <Link to="/colleges" className="btn btn-primary">
          Manage Colleges <FiArrowRight />
        </Link>
      </div>

      <div className="stat-grid">
        <StatCard icon={<FiBookOpen />} iconBg="icon-bg-indigo" label="Total Colleges" value={data.totalColleges} />
        <StatCard icon={<FiLayers />} iconBg="icon-bg-cyan" label="Total Departments" value={data.totalDepartments} />
        <StatCard icon={<FiUsers />} iconBg="icon-bg-green" label="Total Students" value={data.totalStudents} />
        <StatCard icon={<FiUserCheck />} iconBg="icon-bg-amber" label="Total Faculty" value={data.totalFaculty} />
        <StatCard icon={<FiLayers />} iconBg="icon-bg-indigo" label="Total Courses" value={data.totalCourses} />
        <StatCard icon={<FiTrendingUp />} iconBg="icon-bg-green" label="Avg Attendance" value={data.overallAttendancePercentage} suffix="%" />
        <StatCard icon={<FiAward />} iconBg="icon-bg-cyan" label="Overall Pass Rate" value={data.overallPassPercentage} suffix="%" />
      </div>

      <div className="grid-2col">
        <div className="card">
          <div className="card-header">
            <span className="card-title">Students per College</span>
          </div>
          {studentLabels.length ? (
            <BarChart labels={studentLabels} data={studentValues} label="Students" />
          ) : (
            <p className="text-muted">No student data available yet.</p>
          )}
        </div>

        <div className="card">
          <div className="card-header">
            <span className="card-title">Faculty Distribution</span>
          </div>
          {facultyLabels.length ? (
            <DoughnutChart labels={facultyLabels} data={facultyValues} />
          ) : (
            <p className="text-muted">No faculty data available yet.</p>
          )}
        </div>
      </div>

      <div className="grid-2col" style={{ marginTop: 24 }}>
        <div className="card">
          <div className="card-header">
            <span className="card-title">All Colleges</span>
            <Link to="/colleges" className="btn btn-ghost btn-sm">
              View all <FiArrowRight size={14} />
            </Link>
          </div>
          <ul className="flex flex-col gap-12">
            {(data.colleges || []).slice(0, 6).map((college) => (
              <li key={college.id}>
                <Link
                  to={`/colleges/${college.id}`}
                  className="flex items-center justify-between"
                  style={{ padding: '10px 12px', borderRadius: 10, transition: 'background 0.15s' }}
                  onMouseEnter={(e) => (e.currentTarget.style.background = 'var(--bg-hover)')}
                  onMouseLeave={(e) => (e.currentTarget.style.background = 'transparent')}
                >
                  <div>
                    <p className="fw-600" style={{ fontSize: '0.88rem' }}>{college.name}</p>
                    <p className="text-muted" style={{ fontSize: '0.76rem' }}>
                      {college.city ? `${college.city}, ` : ''}{college.state}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="fw-700" style={{ fontSize: '0.85rem' }}>{formatNumber(college.studentCount)} students</p>
                    <p className="text-muted" style={{ fontSize: '0.74rem' }}>{college.departmentCount} departments</p>
                  </div>
                </Link>
              </li>
            ))}
          </ul>
        </div>

        <div className="card">
          <div className="card-header">
            <span className="card-title">Recent Activity</span>
          </div>
          <RecentActivityList activities={data.recentActivities} />
        </div>
      </div>
    </div>
  );
}
