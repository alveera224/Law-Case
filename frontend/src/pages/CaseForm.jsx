import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { createCase, getCaseById, updateCase } from '../api/caseApi';
import { getClients } from '../api/clientApi';
import { getLawyers } from '../api/lawyerApi';
import LoadingSpinner from '../components/LoadingSpinner';
import PageHeader from '../components/PageHeader';
import { useToast } from '../components/Toast';

const CASE_STATUSES = ['OPEN', 'IN_PROGRESS', 'PENDING', 'CLOSED', 'DISMISSED'];

const initialForm = {
  caseTitle: '',
  caseNumber: '',
  caseType: '',
  description: '',
  status: 'OPEN',
  filingDate: '',
  nextHearingDate: '',
  clientId: '',
  lawyerId: '',
};

export default function CaseForm() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = Boolean(id);
  const { showToast } = useToast();

  const [form, setForm] = useState(initialForm);
  const [clients, setClients] = useState([]);
  const [lawyers, setLawyers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [validationErrors, setValidationErrors] = useState({});

  useEffect(() => {
    const loadData = async () => {
      try {
        const [clientsRes, lawyersRes] = await Promise.all([getClients(), getLawyers()]);
        setClients(clientsRes.data);
        setLawyers(lawyersRes.data);

        if (isEdit) {
          const caseRes = await getCaseById(id);
          const caseData = caseRes.data;
          setForm({
            caseTitle: caseData.caseTitle || '',
            caseNumber: caseData.caseNumber || '',
            caseType: caseData.caseType || '',
            description: caseData.description || '',
            status: caseData.status || 'OPEN',
            filingDate: caseData.filingDate || '',
            nextHearingDate: caseData.nextHearingDate || '',
            clientId: String(caseData.clientId),
            lawyerId: String(caseData.lawyerId),
          });
        }
      } catch (err) {
        showToast(err.message || 'Failed to load form data', 'error');
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [id, isEdit]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };



  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setValidationErrors({});

    const payload = {
      ...form,
      clientId: Number(form.clientId),
      lawyerId: Number(form.lawyerId),
      filingDate: form.filingDate || null,
      nextHearingDate: form.nextHearingDate || null,
    };

    try {
      if (isEdit) {
        await updateCase(id, payload);
      } else {
        await createCase(payload);
      }
      showToast(isEdit ? 'Case updated' : 'Case created');
      navigate('/cases');
    } catch (err) {
      if (err.validationErrors) setValidationErrors(err.validationErrors);
      showToast(err.message || 'Failed to save case', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner text="Loading case form..." />;

  return (
    <div className="page">
      <PageHeader
        title={isEdit ? 'Edit Case' : 'Add Case'}
        subtitle={isEdit ? 'Update case details and assignments' : 'Create a new legal case'}
      />

      <div className="card form-card">
        <form onSubmit={handleSubmit} className="form">
          <div className="form-grid">
            <div className="form-group">
              <label htmlFor="caseTitle">Case Title *</label>
              <input
                id="caseTitle"
                name="caseTitle"
                value={form.caseTitle}
                onChange={handleChange}
                required
              />
              {validationErrors.caseTitle && (
                <span className="field-error">{validationErrors.caseTitle}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="caseNumber">Case Number *</label>
              <input
                id="caseNumber"
                name="caseNumber"
                value={form.caseNumber}
                onChange={handleChange}
                required
              />
              {validationErrors.caseNumber && (
                <span className="field-error">{validationErrors.caseNumber}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="caseType">Case Type</label>
              <input id="caseType" name="caseType" value={form.caseType} onChange={handleChange} />
            </div>

            <div className="form-group">
              <label htmlFor="status">Status</label>
              <select id="status" name="status" value={form.status} onChange={handleChange}>
                {CASE_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {status.replace('_', ' ')}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="clientId">Client *</label>
              <select
                id="clientId"
                name="clientId"
                value={form.clientId}
                onChange={handleChange}
                required
              >
                <option value="">Select client</option>
                {clients.map((client) => (
                  <option key={client.id} value={client.id}>
                    {client.fullName}
                  </option>
                ))}
              </select>
              {validationErrors.clientId && (
                <span className="field-error">{validationErrors.clientId}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="lawyerId">Lawyer *</label>
              <select
                id="lawyerId"
                name="lawyerId"
                value={form.lawyerId}
                onChange={handleChange}
                required
              >
                <option value="">Select lawyer</option>
                {lawyers.map((lawyer) => (
                  <option key={lawyer.id} value={lawyer.id}>
                    {lawyer.fullName}
                  </option>
                ))}
              </select>
              {validationErrors.lawyerId && (
                <span className="field-error">{validationErrors.lawyerId}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="filingDate">Filing Date</label>
              <input
                id="filingDate"
                name="filingDate"
                type="date"
                value={form.filingDate}
                onChange={handleChange}
              />
            </div>

            <div className="form-group">
              <label htmlFor="nextHearingDate">Next Hearing Date</label>
              <input
                id="nextHearingDate"
                name="nextHearingDate"
                type="date"
                value={form.nextHearingDate}
                onChange={handleChange}
              />
            </div>

            <div className="form-group full-width">
              <label htmlFor="description">Description</label>
              <textarea
                id="description"
                name="description"
                rows="4"
                value={form.description}
                onChange={handleChange}
              />
            </div>


          </div>

          <div className="form-actions">
            <Link to="/cases" className="btn btn-secondary">
              Cancel
            </Link>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Saving...' : isEdit ? 'Update Case' : 'Create Case'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
