import { useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import Sidebar from './Sidebar';
import Header from './Header';

const ROUTE_TITLES = {
  '/': { title: 'Dashboard', subtitle: 'Centralized overview across all colleges' },
  '/colleges': { title: 'Colleges', subtitle: 'Manage all institutions in the system' },
  '/departments': { title: 'Departments', subtitle: 'Manage departments across colleges' },
  '/courses': { title: 'Courses', subtitle: 'Manage courses offered across colleges' },
  '/students': { title: 'Students', subtitle: 'Manage student records' },
  '/faculty': { title: 'Faculty', subtitle: 'Manage faculty members' },
  '/attendance': { title: 'Attendance', subtitle: 'Track and manage attendance records' },
  '/results': { title: 'Results', subtitle: 'Track and manage academic results' },
};

function resolveTitle(pathname) {
  if (ROUTE_TITLES[pathname]) return ROUTE_TITLES[pathname];
  if (pathname.startsWith('/colleges/')) {
    return { title: 'College Details', subtitle: 'Complete profile, analytics, and activity' };
  }
  return { title: 'CampusHub', subtitle: '' };
}

export default function AppLayout() {
  const [mobileOpen, setMobileOpen] = useState(false);
  const location = useLocation();
  const { title, subtitle } = resolveTitle(location.pathname);

  return (
    <div className="app-shell">
      <Sidebar mobileOpen={mobileOpen} onCloseMobile={() => setMobileOpen(false)} />
      <div className="app-main">
        <Header
          title={title}
          subtitle={subtitle}
          onToggleMobileSidebar={() => setMobileOpen((o) => !o)}
        />
        <main className="app-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
