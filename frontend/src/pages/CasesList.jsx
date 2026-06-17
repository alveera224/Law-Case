import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { deleteCase, getCases, updateCaseStatus } from '../api/caseApi';
import { getClients } from '../api/clientApi';
import { getLawyers } from '../api/lawyerApi';
import ConfirmModal from '../components/ConfirmModal';
import EmptyState from '../components/EmptyState';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

const CASE_STATUSES = ['OPEN', 'IN_PROGRESS', 'PENDING', 'CLOSED', 'DISMISSED'];

export default function CasesList() {
  const [cases, setCases] = useState([]);
  const [clients, setClients] = useState([]);
  const [lawyers, setLawyers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [deleteId, setDeleteId] = useState(null);
  const [filters, setFilters] = useState({ status: '', caseType: '', lawyerId: '', clientId: '' });
  const { showToast } = useToast();

  useEffect(() => {
    const loadRefs = async () => {
      try {
        const [c, l] = await Promise.all([getClients(), getLawyers()]);
        setClients(c.data);
        setLawyers(l.data);
      } catch {
        /* optional */
      }
    };
    loadRefs();
  }, []);

  const loadCases = async () => {
    try {
      setLoading(true);
      const params = {};
      if (filters.status) params.status = filters.status;
      if (filters.caseType) params.caseType = filters.caseType;
      if (filters.lawyerId) params.lawyerId = filters.lawyerId;
      if (filters.clientId) params.clientId = filters.clientId;
      const response = await getCases(params);
      setCases(response.data);
    } catch (err) {
      showToast(err.message || 'Failed to load cases', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCases();
  }, [filters]);

  const handleStatusChange = async (id, status) => {
    try {
      const response = await updateCaseStatus(id, status);
      setCases((prev) => prev.map((item) => (item.id === id ? response.data : item)));
      showToast('Case status updated');
    } catch (err) {
      showToast(err.message || 'Failed to update status', 'error');
    }
  };

  const handleDelete = async () => {
    try {
      await deleteCase(deleteId);
      setCases((prev) => prev.filter((item) => item.id !== deleteId));
      showToast('Case deleted successfully');
    } catch (err) {
      showToast(err.message || 'Failed to delete case', 'error');
    } finally {
      setDeleteId(null);
    }
  };

  return (
    <div className="page">
      <PageHeader title="Cases" subtitle="Track legal cases and assignments" actionLabel="+ Add Case" actionTo="/cases/new" />

      <div className="card filter-bar filters-grid">
        <select value={filters.status} onChange={(e) => setFilters((f) => ({ ...f, status: e.target.value }))}>
          <option value="">All Statuses</option>
          {CASE_STATUSES.map((s) => <option key={s} value={s}>{s.replace('_', ' ')}</option>)}
        </select>
        <input type="text" placeholder="Filter by case type..." value={filters.caseType} onChange={(e) => setFilters((f) => ({ ...f, caseType: e.target.value }))} />
        <select value={filters.clientId} onChange={(e) => setFilters((f) => ({ ...f, clientId: e.target.value }))}>
          <option value="">All Clients</option>
          {clients.map((c) => <option key={c.id} value={c.id}>{c.fullName}</option>)}
        </select>
        <select value={filters.lawyerId} onChange={(e) => setFilters((f) => ({ ...f, lawyerId: e.target.value }))}>
          <option value="">All Lawyers</option>
          {lawyers.map((l) => <option key={l.id} value={l.id}>{l.fullName}</option>)}
        </select>
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner text="Loading cases..." />
        ) : cases.length === 0 ? (
          <EmptyState title="No cases found" message="Create a case or adjust your filters." action={<Link to="/cases/new" className="btn btn-primary">Add Case</Link>} />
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
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {cases.map((item) => (
                  <tr key={item.id}>
                    <td>{item.caseNumber}</td>
                    <td>{item.caseTitle}</td>
                    <td>{item.clientName}</td>
                    <td>{item.lawyerName}</td>
                    <td>
                      <select className="status-select" value={item.status} onChange={(e) => handleStatusChange(item.id, e.target.value)}>
                        {CASE_STATUSES.map((s) => <option key={s} value={s}>{s.replace('_', ' ')}</option>)}
                      </select>
                    </td>
                    <td className="actions">
                      <Link to={`/cases/${item.id}`} className="btn btn-sm btn-secondary">Details</Link>
                      <Link to={`/cases/edit/${item.id}`} className="btn btn-sm btn-secondary">Edit</Link>
                      <button type="button" className="btn btn-sm btn-danger" onClick={() => setDeleteId(item.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <ConfirmModal open={Boolean(deleteId)} title="Delete Case" message="Are you sure you want to delete this case?" onConfirm={handleDelete} onCancel={() => setDeleteId(null)} />
    </div>
  );
}
