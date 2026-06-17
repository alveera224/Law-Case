import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { deleteClient, getClients } from '../api/clientApi';
import ConfirmModal from '../components/ConfirmModal';
import EmptyState from '../components/EmptyState';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

export default function ClientsList() {
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [deleteId, setDeleteId] = useState(null);
  const { showToast } = useToast();

  const loadClients = async (query = '') => {
    try {
      setLoading(true);
      const response = await getClients(query || undefined);
      setClients(response.data);
    } catch (err) {
      showToast(err.message || 'Failed to load clients', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const timer = setTimeout(() => loadClients(search), 300);
    return () => clearTimeout(timer);
  }, [search]);

  const handleDelete = async () => {
    try {
      await deleteClient(deleteId);
      setClients((prev) => prev.filter((c) => c.id !== deleteId));
      showToast('Client deleted successfully');
    } catch (err) {
      showToast(err.message || 'Failed to delete client', 'error');
    } finally {
      setDeleteId(null);
    }
  };

  return (
    <div className="page">
      <PageHeader title="Clients" subtitle="Manage client records" actionLabel="+ Add Client" actionTo="/clients/new" />

      <div className="card filter-bar">
        <input
          type="search"
          placeholder="Search by name, email, or phone..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="search-input"
        />
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner text="Loading clients..." />
        ) : clients.length === 0 ? (
          <EmptyState
            title="No clients found"
            message={search ? 'Try a different search term.' : 'Add your first client to get started.'}
            action={!search && <Link to="/clients/new" className="btn btn-primary">Add Client</Link>}
          />
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>Case Type</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {clients.map((client) => (
                  <tr key={client.id}>
                    <td>{client.fullName}</td>
                    <td>{client.email || '-'}</td>
                    <td>{client.phone}</td>
                    <td>{client.caseType || '-'}</td>
                    <td className="actions">
                      <Link to={`/clients/edit/${client.id}`} className="btn btn-sm btn-secondary">Edit</Link>
                      <button type="button" className="btn btn-sm btn-danger" onClick={() => setDeleteId(client.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <ConfirmModal
        open={Boolean(deleteId)}
        title="Delete Client"
        message="Are you sure you want to delete this client?"
        onConfirm={handleDelete}
        onCancel={() => setDeleteId(null)}
      />
    </div>
  );
}
