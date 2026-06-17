import { useEffect, useState } from 'react';
import { createHearing, getHearingsByCase, updateHearing } from '../api/hearingApi';
import { getCases } from '../api/caseApi';
import EmptyState from '../components/EmptyState';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

const HEARING_STATUSES = ['SCHEDULED', 'COMPLETED', 'POSTPONED', 'CANCELLED'];

const initialForm = {
  hearingDate: '',
  courtName: '',
  judgeName: '',
  remarks: '',
  status: 'SCHEDULED',
  caseId: '',
};

export default function HearingsList() {
  const [cases, setCases] = useState([]);
  const [selectedCaseId, setSelectedCaseId] = useState('');
  const [hearings, setHearings] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [hearingsLoading, setHearingsLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [dateFilters, setDateFilters] = useState({ startDate: '', endDate: '' });
  const { showToast } = useToast();

  useEffect(() => {
    const loadCases = async () => {
      try {
        const response = await getCases();
        setCases(response.data);
        if (response.data.length > 0) {
          setSelectedCaseId(String(response.data[0].id));
        }
      } catch (err) {
        showToast(err.message || 'Failed to load cases', 'error');
      } finally {
        setLoading(false);
      }
    };
    loadCases();
  }, [showToast]);

  const loadHearings = async () => {
    if (!selectedCaseId) {
      setHearings([]);
      return;
    }
    try {
      setHearingsLoading(true);
      const params = {};
      if (dateFilters.startDate) params.startDate = `${dateFilters.startDate}T00:00:00`;
      if (dateFilters.endDate) params.endDate = `${dateFilters.endDate}T23:59:59`;
      const response = await getHearingsByCase(selectedCaseId, params);
      setHearings(response.data);
    } catch (err) {
      showToast(err.message || 'Failed to load hearings', 'error');
    } finally {
      setHearingsLoading(false);
    }
  };

  useEffect(() => {
    loadHearings();
  }, [selectedCaseId, dateFilters]);

  const resetForm = () => {
    setForm({ ...initialForm, caseId: selectedCaseId });
    setEditingId(null);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleEdit = (hearing) => {
    setEditingId(hearing.id);
    setForm({
      hearingDate: hearing.hearingDate ? hearing.hearingDate.slice(0, 16) : '',
      courtName: hearing.courtName || '',
      judgeName: hearing.judgeName || '',
      remarks: hearing.remarks || '',
      status: hearing.status || 'SCHEDULED',
      caseId: String(hearing.caseId),
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);

    const payload = {
      ...form,
      caseId: Number(form.caseId || selectedCaseId),
      hearingDate: form.hearingDate ? `${form.hearingDate}:00` : null,
    };

    try {
      if (editingId) await updateHearing(editingId, payload);
      else await createHearing(payload);
      showToast(editingId ? 'Hearing updated' : 'Hearing created');
      await loadHearings();
      resetForm();
    } catch (err) {
      showToast(err.message || 'Failed to save hearing', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner text="Loading hearings..." />;

  return (
    <div className="page">
      <PageHeader title="Hearings" subtitle="Schedule and manage court hearings by case" />

      <div className="card form-card">
        <div className="form-group">
          <label htmlFor="selectedCase">Select Case</label>
          <select
            id="selectedCase"
            value={selectedCaseId}
            onChange={(e) => {
              setSelectedCaseId(e.target.value);
              resetForm();
            }}
          >
            <option value="">Select a case</option>
            {cases.map((item) => (
              <option key={item.id} value={item.id}>
                {item.caseNumber} - {item.caseTitle}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="card filter-bar filters-grid">
        <div className="form-group">
          <label htmlFor="startDate">From Date</label>
          <input
            id="startDate"
            type="date"
            value={dateFilters.startDate}
            onChange={(e) => setDateFilters((f) => ({ ...f, startDate: e.target.value }))}
          />
        </div>
        <div className="form-group">
          <label htmlFor="endDate">To Date</label>
          <input
            id="endDate"
            type="date"
            value={dateFilters.endDate}
            onChange={(e) => setDateFilters((f) => ({ ...f, endDate: e.target.value }))}
          />
        </div>
        <button
          type="button"
          className="btn btn-secondary filter-reset"
          onClick={() => setDateFilters({ startDate: '', endDate: '' })}
        >
          Clear Dates
        </button>
      </div>

      <div className="card form-card">
        <h3 className="section-title">{editingId ? 'Edit Hearing' : 'Add Hearing'}</h3>
        <form onSubmit={handleSubmit} className="form">
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="hearingDate">Hearing Date & Time *</label>
              <input id="hearingDate" name="hearingDate" type="datetime-local" value={form.hearingDate} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label htmlFor="courtName">Court Name</label>
              <input id="courtName" name="courtName" value={form.courtName} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label htmlFor="judgeName">Judge Name</label>
              <input id="judgeName" name="judgeName" value={form.judgeName} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label htmlFor="status">Status</label>
              <select id="status" name="status" value={form.status} onChange={handleChange}>
                {HEARING_STATUSES.map((status) => (
                  <option key={status} value={status}>{status}</option>
                ))}
              </select>
            </div>
            <div className="form-group full-width">
              <label htmlFor="remarks">Remarks</label>
              <textarea id="remarks" name="remarks" rows="3" value={form.remarks} onChange={handleChange} />
            </div>
          </div>
          <div className="form-actions">
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={resetForm}>Cancel Edit</button>
            )}
            <button type="submit" className="btn btn-primary" disabled={submitting || !selectedCaseId}>
              {submitting ? 'Saving...' : editingId ? 'Update Hearing' : 'Add Hearing'}
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <h3 className="section-title">Hearings for Selected Case</h3>
        {hearingsLoading ? (
          <LoadingSpinner text="Loading hearings..." />
        ) : hearings.length === 0 ? (
          <EmptyState title="No hearings" message="No hearings found for this case and date range." />
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Date & Time</th>
                  <th>Court</th>
                  <th>Judge</th>
                  <th>Status</th>
                  <th>Remarks</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {hearings.map((hearing) => (
                  <tr key={hearing.id}>
                    <td>{new Date(hearing.hearingDate).toLocaleString()}</td>
                    <td>{hearing.courtName || '-'}</td>
                    <td>{hearing.judgeName || '-'}</td>
                    <td><span className={`badge badge-${hearing.status.toLowerCase()}`}>{hearing.status}</span></td>
                    <td>{hearing.remarks || '-'}</td>
                    <td className="actions">
                      <button type="button" className="btn btn-sm btn-secondary" onClick={() => handleEdit(hearing)}>Edit</button>
                    </td>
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
