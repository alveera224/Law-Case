import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { createClient, getClientById, updateClient } from '../api/clientApi';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

const initialForm = { fullName: '', email: '', phone: '', address: '', caseType: '' };

export default function ClientForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const { showToast } = useToast();

  const [form, setForm] = useState(initialForm);
  const [loading, setLoading] = useState(isEdit);
  const [submitting, setSubmitting] = useState(false);
  const [validationErrors, setValidationErrors] = useState({});

  useEffect(() => {
    if (!isEdit) return;
    const loadClient = async () => {
      try {
        const response = await getClientById(id);
        const client = response.data;
        setForm({
          fullName: client.fullName || '',
          email: client.email || '',
          phone: client.phone || '',
          address: client.address || '',
          caseType: client.caseType || '',
        });
      } catch (err) {
        showToast(err.message || 'Failed to load client', 'error');
      } finally {
        setLoading(false);
      }
    };
    loadClient();
  }, [id, isEdit, showToast]);

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setValidationErrors({});
    try {
      if (isEdit) await updateClient(id, form);
      else await createClient(form);
      showToast(isEdit ? 'Client updated' : 'Client created');
      navigate('/clients');
    } catch (err) {
      if (err.validationErrors) setValidationErrors(err.validationErrors);
      showToast(err.message || 'Failed to save client', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner text="Loading client..." />;

  return (
    <div className="page">
      <PageHeader title={isEdit ? 'Edit Client' : 'Add Client'} subtitle={isEdit ? 'Update client information' : 'Register a new client'} />
      <div className="card form-card">
        <form onSubmit={handleSubmit} className="form">
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="fullName">Full Name *</label>
              <input id="fullName" name="fullName" value={form.fullName} onChange={handleChange} required />
              {validationErrors.fullName && <span className="field-error">{validationErrors.fullName}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="email">Email</label>
              <input id="email" name="email" type="email" value={form.email} onChange={handleChange} />
              {validationErrors.email && <span className="field-error">{validationErrors.email}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="phone">Phone *</label>
              <input id="phone" name="phone" value={form.phone} onChange={handleChange} required />
              {validationErrors.phone && <span className="field-error">{validationErrors.phone}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="caseType">Case Type</label>
              <input id="caseType" name="caseType" value={form.caseType} onChange={handleChange} />
            </div>
            <div className="form-group full-width">
              <label htmlFor="address">Address</label>
              <textarea id="address" name="address" rows="3" value={form.address} onChange={handleChange} />
            </div>
          </div>
          <div className="form-actions">
            <Link to="/clients" className="btn btn-secondary">Cancel</Link>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Saving...' : isEdit ? 'Update Client' : 'Create Client'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
