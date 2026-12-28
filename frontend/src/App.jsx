import { NavLink, Route, Routes } from 'react-router-dom';
import ProjectListPage from './pages/ProjectListPage.jsx';
import NewProjectPage from './pages/NewProjectPage.jsx';
import ProjectDetailPage from './pages/ProjectDetailPage.jsx';
import BacklogPage from './pages/BacklogPage.jsx';
import ActivityPage from './pages/ActivityPage.jsx';

export default function App() {
  return (
    <div className="shell">
      <header className="topbar">
        <span className="brand">Project Prioritisation Portal</span>
        <nav>
          <NavLink to="/" end>Projects</NavLink>
          <NavLink to="/backlog">Backlog</NavLink>
          <NavLink to="/activity">Activity</NavLink>
          <NavLink to="/new" className="nav-cta">New request</NavLink>
        </nav>
      </header>
      <main className="content">
        <Routes>
          <Route path="/" element={<ProjectListPage />} />
          <Route path="/new" element={<NewProjectPage />} />
          <Route path="/projects/:id" element={<ProjectDetailPage />} />
          <Route path="/backlog" element={<BacklogPage />} />
          <Route path="/activity" element={<ActivityPage />} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </div>
  );
}
