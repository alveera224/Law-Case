import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getDashboardStats } from '../api/dashboardApi';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';
import { useAuth } from '../api/AuthContext';

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();
  const { user } = useAuth();

  useEffect(() => {
    const load = async () => {
      try {
        const res = await getDashboardStats();
        setStats(res.data);
      } catch (err) {
        showToast(err.message || 'Failed to load dashboard', 'error');
      } finally {
        setLoading(false);
      }
    };
    if (user) {
      load();
    }
  }, [user, showToast]);

  if (loading) return <LoadingSpinner text="Loading dashboard..." />;

  const cards = [
    { label: 'Total Clients', value: stats?.totalClients, color: 'blue' },
    { label: 'Total Lawyers', value: stats?.totalLawyers, color: 'purple' },
    { label: 'Total Cases', value: stats?.totalCases, color: 'indigo' },
    { label: 'Active Cases', value: stats?.activeCases, color: 'green' },
    { label: 'Closed Cases', value: stats?.closedCases, color: 'gray' },
    { label: 'Upcoming Hearings', value: stats?.upcomingHearings, color: 'orange' },
  ];

  return (
    <div className="page">
      <PageHeader title="Dashboard" subtitle="Overview of your law practice" />

      <div className="stats-grid">
        {cards.map((card) => (
          <div key={card.label} className={`stat-card stat-${card.color}`}>
            <span className="stat-value">{card.value ?? 0}</span>
            <span className="stat-label">{card.label}</span>
          </div>
        ))}
      </div>

      <div className="card">
        <div className="section-header">
          <h3 className="section-title">Recent Cases</h3>
          <Link to="/cases" className="btn btn-sm btn-secondary">View All</Link>
        </div>
        {!stats?.recentCases?.length ? (
          <p className="empty-text">No cases yet.</p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Case #</th>
                  <th>Title</th>
                  <th>Client</th>
                  <th>Lawyer</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {stats.recentCases.map((c) => (
                  <tr key={c.id}>
                    <td>{c.caseNumber}</td>
                    <td>{c.caseTitle}</td>
                    <td>{c.clientName}</td>
                    <td>{c.lawyerName}</td>
                    <td><span className={`badge badge-status-${c.status?.toLowerCase()}`}>{c.status?.replace('_', ' ')}</span></td>
                    <td><Link to={`/cases/${c.id}`} className="btn btn-sm btn-secondary">Details</Link></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
