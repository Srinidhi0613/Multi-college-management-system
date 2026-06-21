# College Management System — Frontend

React 18 + Vite SPA. See the [root README](../README.md) for full setup instructions.

## Quick Start

```bash
npm install
cp .env.example .env
npm run dev
```

App URL: `http://localhost:5173`

## Environment Variables

| Variable              | Default                          | Description           |
|-------------------------|------------------------------------|--------------------------|
| `VITE_API_BASE_URL`     | `http://localhost:8080/api`        | Backend API base URL  |

## Scripts

| Command            | Description                          |
|----------------------|------------------------------------------|
| `npm run dev`         | Start the Vite dev server               |
| `npm run build`       | Production build to `dist/`             |
| `npm run preview`     | Preview the production build locally    |
| `npm run lint`        | Run ESLint                              |

## Project Structure

```
src/
├── components/
│   ├── layout/      # Sidebar, Header, AppLayout
│   ├── common/       # Modal, Loader, Pagination, StatCard, etc.
│   ├── charts/        # Chart.js wrapper components
│   ├── forms/          # Entity create/edit forms
│   └── tables/          # DataTable, RecentActivityList
├── pages/                 # Route-level pages (one per resource)
├── services/                # Axios-based API service modules
├── hooks/                     # useFetch, useDebounce, useColleges
├── context/                     # ThemeContext (dark/light mode)
├── utils/                         # Formatters, validation helpers
└── styles/                          # CSS design tokens & component styles
```
