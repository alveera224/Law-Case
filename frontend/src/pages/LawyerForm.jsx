import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { createLawyer, getLawyerById, updateLawyer } from '../api/lawyerApi';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

const initialForm = { fullName: '', email: '', phone: '', specialization: '', experienceYears: 0 };

export default function LawyerForm() {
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
    const loadLawyer = async () => {
      try {
        const response = await getLawyerById(id);
        const lawyer = response.data;
        setForm({
          fullName: lawyer.fullName || '',
          email: lawyer.email || '',
          phone: lawyer.phone || '',
          specialization: lawyer.specialization || '',
          experienceYears: lawyer.experienceYears ?? 0,
        });
      } catch (err) {
        showToast(err.message || 'Failed to load lawyer', 'error');
      } finally {
        setLoading(false);
      }
    };
    loadLawyer();
  }, [id, isEdit, showToast]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: name === 'experienceYears' ? Number(value) : value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setValidationErrors({});
    try {
      if (isEdit) await updateLawyer(id, form);
      else await createLawyer(form);
      showToast(isEdit ? 'Lawyer updated' : 'Lawyer created');
      navigate('/lawyers');
    } catch (err) {
      if (err.validationErrors) setValidationErrors(err.validationErrors);
      showToast(err.message || 'Failed to save lawyer', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner text="Loading lawyer..." />;

  return (
    <div className="page">
      <PageHeader title={isEdit ? 'Edit Lawyer' : 'Add Lawyer'} subtitle={isEdit ? 'Update lawyer profile' : 'Register a new lawyer'} />
      <div className="card form-card">
        <form onSubmit={handleSubmit} className="form">
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="fullName">Full Name *</label>
              <input id="fullName" name="fullName" value={form.fullName} onChange={handleChange} required />
              {validationErrors.fullName && <span className="field-error">{validationErrors.fullName}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="email">Email *</label>
              <input id="email" name="email" type="email" value={form.email} onChange={handleChange} required />
              {validationErrors.email && <span className="field-error">{validationErrors.email}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="phone">Phone *</label>
              <input id="phone" name="phone" value={form.phone} onChange={handleChange} required />
              {validationErrors.phone && <span className="field-error">{validationErrors.phone}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="specialization">Specialization</label>
              <input id="specialization" name="specialization" value={form.specialization} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label htmlFor="experienceYears">Experience (Years) *</label>
              <input id="experienceYears" name="experienceYears" type="number" min="0" value={form.experienceYears} onChange={handleChange} required />
              {validationErrors.experienceYears && <span className="field-error">{validationErrors.experienceYears}</span>}
            </div>
          </div>
          <div className="form-actions">
            <Link to="/lawyers" className="btn btn-secondary">Cancel</Link>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Saving...' : isEdit ? 'Update Lawyer' : 'Create Lawyer'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
