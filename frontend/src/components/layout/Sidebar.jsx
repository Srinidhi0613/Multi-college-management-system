import { useState } from 'react';
import { NavLink } from 'react-router-dom';
import {
  FiGrid,
  FiBookOpen,
  FiUsers,
  FiUserCheck,
  FiLayers,
  FiCalendar,
  FiAward,
  FiChevronsLeft,
  FiChevronsRight,
} from 'react-icons/fi';
import { classNames } from '../../utils/formatters';

const NAV_ITEMS = [
  { section: 'Overview', links: [{ to: '/', label: 'Dashboard', icon: FiGrid, end: true }] },
  {
    section: 'Institutions',
    links: [
      { to: '/colleges', label: 'Colleges', icon: FiBookOpen },
      { to: '/departments', label: 'Departments', icon: FiLayers },
      { to: '/courses', label: 'Courses', icon: FiLayers },
    ],
  },
  {
    section: 'People',
    links: [
      { to: '/students', label: 'Students', icon: FiUsers },
      { to: '/faculty', label: 'Faculty', icon: FiUserCheck },
    ],
  },
  {
    section: 'Academics',
    links: [
      { to: '/attendance', label: 'Attendance', icon: FiCalendar },
      { to: '/results', label: 'Results', icon: FiAward },
    ],
  },
];

export default function Sidebar({ mobileOpen, onCloseMobile }) {
  const [collapsed, setCollapsed] = useState(false);

  return (
    <aside className={classNames('sidebar', collapsed && 'collapsed', mobileOpen && 'mobile-open')}>
      <div className="sidebar-brand">
        <div className="sidebar-brand-icon">CM</div>
        {!collapsed && (
          <div className="sidebar-brand-text">
            CampusHub
            <span>Multi-College Suite</span>
          </div>
        )}
      </div>

      <nav className="sidebar-nav">
        {NAV_ITEMS.map((group) => (
          <div key={group.section}>
            {!collapsed && <div className="sidebar-section-label">{group.section}</div>}
            {group.links.map(({ to, label, icon: Icon, end }) => (
              <NavLink
                key={to}
                to={to}
                end={end}
                onClick={onCloseMobile}
                className={({ isActive }) => classNames('sidebar-link', isActive && 'active')}
                title={collapsed ? label : undefined}
              >
                <Icon />
                {!collapsed && <span>{label}</span>}
              </NavLink>
            ))}
          </div>
        ))}
      </nav>

      <button className="sidebar-collapse-btn" onClick={() => setCollapsed((c) => !c)}>
        {collapsed ? <FiChevronsRight /> : <FiChevronsLeft />}
      </button>

      {!collapsed && (
        <div className="sidebar-footer">
          © {new Date().getFullYear()} CampusHub. All rights reserved.
        </div>
      )}
    </aside>
  );
}
