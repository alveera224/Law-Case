import { useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getCaseById } from '../api/caseApi';
import { deleteDocument, downloadDocument, getDocumentsByCase, uploadDocument } from '../api/documentApi';
import { getHearingsByCase } from '../api/hearingApi';
import ConfirmModal from '../components/ConfirmModal';
import LoadingSpinner from '../components/LoadingSpinner';
import { useToast } from '../components/Toast';

const ALLOWED_TYPES = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'image/png', 'image/jpeg'];

export default function CaseDetails() {
  const { id } = useParams();
  const fileRef = useRef(null);
  const { showToast } = useToast();

  const [caseData, setCaseData] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [hearings, setHearings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [deleteDocId, setDeleteDocId] = useState(null);

  const loadAll = async () => {
    try {
      setLoading(true);
      const [caseRes, docsRes, hearingsRes] = await Promise.all([
        getCaseById(id),
        getDocumentsByCase(id),
        getHearingsByCase(id),
      ]);
      setCaseData(caseRes.data);
      setDocuments(docsRes.data);
      setHearings(hearingsRes.data);
    } catch (err) {
      showToast(err.message || 'Failed to load case', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, [id]);

  const handleUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    if (!ALLOWED_TYPES.includes(file.type)) {
      showToast('Only PDF, DOCX, PNG, and JPG files are allowed', 'error');
      return;
    }
    if (file.size > 10 * 1024 * 1024) {
      showToast('File size must be under 10MB', 'error');
      return;
    }

    try {
      setUploading(true);
      await uploadDocument(id, file);
      showToast('Document uploaded successfully');
      const docsRes = await getDocumentsByCase(id);
      setDocuments(docsRes.data);
    } catch (err) {
      showToast(err.message || 'Upload failed', 'error');
    } finally {
      setUploading(false);
      if (fileRef.current) fileRef.current.value = '';
    }
  };

  const handleDownload = async (docId) => {
    try {
      const { blob, filename } = await downloadDocument(docId);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      URL.revokeObjectURL(url);
    } catch {
      showToast('Download failed', 'error');
    }
  };

  const handleDeleteDoc = async () => {
    try {
      await deleteDocument(deleteDocId);
      setDocuments((prev) => prev.filter((d) => d.id !== deleteDocId));
      showToast('Document deleted');
    } catch (err) {
      showToast(err.message || 'Delete failed', 'error');
    } finally {
      setDeleteDocId(null);
    }
  };



  if (loading) return <LoadingSpinner text="Loading case details..." />;
  if (!caseData) return <p className="empty-text">Case not found.</p>;

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <Link to="/cases" className="back-link">← Back to Cases</Link>
          <h2>{caseData.caseTitle}</h2>
          <p className="page-subtitle">Case #{caseData.caseNumber}</p>
        </div>
        <Link to={`/cases/edit/${id}`} className="btn btn-primary">Edit Case</Link>
      </div>

      <div className="detail-grid">
        <div className="card">
          <h3 className="section-title">Case Information</h3>
          <dl className="detail-list">
            <div><dt>Status</dt><dd><span className={`badge badge-status-${caseData.status?.toLowerCase()}`}>{caseData.status?.replace('_', ' ')}</span></dd></div>
            <div><dt>Type</dt><dd>{caseData.caseType || '-'}</dd></div>
            <div><dt>Client</dt><dd>{caseData.clientName}</dd></div>
            <div><dt>Lawyer</dt><dd>{caseData.lawyerName}</dd></div>
            <div><dt>Filing Date</dt><dd>{caseData.filingDate || '-'}</dd></div>
            <div><dt>Next Hearing</dt><dd>{caseData.nextHearingDate || '-'}</dd></div>
            <div className="full"><dt>Description</dt><dd>{caseData.description || '-'}</dd></div>
          </dl>
        </div>


      </div>

      <div className="card">
        <div className="section-header">
          <h3 className="section-title">Documents</h3>
          <div>
            <input ref={fileRef} type="file" accept=".pdf,.docx,.png,.jpg,.jpeg" onChange={handleUpload} hidden id="doc-upload" />
            <label htmlFor="doc-upload" className={`btn btn-sm btn-primary ${uploading ? 'disabled' : ''}`}>
              {uploading ? 'Uploading...' : '+ Upload Document'}
            </label>
          </div>
        </div>
        {documents.length === 0 ? (
          <p className="empty-text">No documents uploaded. PDF, DOCX, PNG, JPG up to 10MB.</p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>File Name</th>
                  <th>Type</th>
                  <th>Size</th>
                  <th>Uploaded</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {documents.map((doc) => (
                  <tr key={doc.id}>
                    <td>{doc.originalFileName}</td>
                    <td>{doc.contentType}</td>
                    <td>{(doc.fileSize / 1024).toFixed(1)} KB</td>
                    <td>{doc.createdAt ? new Date(doc.createdAt).toLocaleString() : '-'}</td>
                    <td className="actions">
                      <button type="button" className="btn btn-sm btn-secondary" onClick={() => handleDownload(doc.id)}>Download</button>
                      <button type="button" className="btn btn-sm btn-danger" onClick={() => setDeleteDocId(doc.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="card">
        <h3 className="section-title">Hearings</h3>
        {hearings.length === 0 ? (
          <p className="empty-text">No hearings scheduled. <Link to="/hearings">Manage hearings</Link></p>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Court</th>
                  <th>Judge</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {hearings.map((h) => (
                  <tr key={h.id}>
                    <td>{new Date(h.hearingDate).toLocaleString()}</td>
                    <td>{h.courtName || '-'}</td>
                    <td>{h.judgeName || '-'}</td>
                    <td><span className={`badge badge-${h.status?.toLowerCase()}`}>{h.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <ConfirmModal
        open={Boolean(deleteDocId)}
        title="Delete Document"
        message="Are you sure you want to delete this document? This cannot be undone."
        onConfirm={handleDeleteDoc}
        onCancel={() => setDeleteDocId(null)}
      />
    </div>
  );
}
