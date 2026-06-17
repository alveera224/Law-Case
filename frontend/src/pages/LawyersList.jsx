import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { deleteLawyer, getLawyers } from '../api/lawyerApi';
import ConfirmModal from '../components/ConfirmModal';
import EmptyState from '../components/EmptyState';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

export default function LawyersList() {
  const [lawyers, setLawyers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [specialization, setSpecialization] = useState('');
  const [deleteId, setDeleteId] = useState(null);
  const { showToast } = useToast();

  const loadLawyers = async (spec = '') => {
    try {
      setLoading(true);
      const response = await getLawyers(spec || undefined);
      setLawyers(response.data);
    } catch (err) {
      showToast(err.message || 'Failed to load lawyers', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const timer = setTimeout(() => loadLawyers(specialization), 300);
    return () => clearTimeout(timer);
  }, [specialization]);

  const handleDelete = async () => {
    try {
      await deleteLawyer(deleteId);
      setLawyers((prev) => prev.filter((l) => l.id !== deleteId));
      showToast('Lawyer deleted successfully');
    } catch (err) {
      showToast(err.message || 'Failed to delete lawyer', 'error');
    } finally {
      setDeleteId(null);
    }
  };

  return (
    <div className="page">
      <PageHeader title="Lawyers" subtitle="Manage lawyer profiles" actionLabel="+ Add Lawyer" actionTo="/lawyers/new" />

      <div className="card filter-bar">
        <input
          type="search"
          placeholder="Search by specialization..."
          value={specialization}
          onChange={(e) => setSpecialization(e.target.value)}
          className="search-input"
        />
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner text="Loading lawyers..." />
        ) : lawyers.length === 0 ? (
          <EmptyState
            title="No lawyers found"
            message={specialization ? 'Try a different specialization.' : 'Add your first lawyer to get started.'}
            action={!specialization && <Link to="/lawyers/new" className="btn btn-primary">Add Lawyer</Link>}
          />
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>Specialization</th>
                  <th>Experience</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {lawyers.map((lawyer) => (
                  <tr key={lawyer.id}>
                    <td>{lawyer.fullName}</td>
                    <td>{lawyer.email}</td>
                    <td>{lawyer.phone}</td>
                    <td>{lawyer.specialization || '-'}</td>
                    <td>{lawyer.experienceYears ?? 0} years</td>
                    <td className="actions">
                      <Link to={`/lawyers/edit/${lawyer.id}`} className="btn btn-sm btn-secondary">Edit</Link>
                      <button type="button" className="btn btn-sm btn-danger" onClick={() => setDeleteId(lawyer.id)}>Delete</button>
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
        title="Delete Lawyer"
        message="Are you sure you want to delete this lawyer?"
        onConfirm={handleDelete}
        onCancel={() => setDeleteId(null)}
      />
    </div>
  );
}
