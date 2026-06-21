import { FiSun, FiMoon, FiMenu } from 'react-icons/fi';
import { useTheme } from '../../context/ThemeContext';

export default function Header({ title, subtitle, onToggleMobileSidebar }) {
  const { theme, toggleTheme } = useTheme();

  return (
    <header className="app-header">
      <div className="flex items-center gap-12">
        <button
          className="btn btn-ghost btn-icon"
          style={{ display: 'none' }}
          id="mobile-menu-btn"
          onClick={onToggleMobileSidebar}
          aria-label="Toggle menu"
        >
          <FiMenu size={18} />
        </button>
        <div>
          <div className="app-header-title">{title}</div>
          {subtitle && <div className="app-header-subtitle">{subtitle}</div>}
        </div>
      </div>

      <div className="app-header-actions">
        <button className="theme-toggle-btn" onClick={toggleTheme} aria-label="Toggle theme">
          {theme === 'dark' ? <FiSun size={18} /> : <FiMoon size={18} />}
        </button>
        <div className="user-chip">
          <div className="user-avatar">AD</div>
          <span className="user-chip-name">Admin</span>
        </div>
      </div>
    </header>
  );
}
