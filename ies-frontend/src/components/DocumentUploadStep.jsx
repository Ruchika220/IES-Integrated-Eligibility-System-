import { useState, useEffect, useCallback } from 'react';
import { DOCUMENT_TYPES, REQUIRED_DOCUMENT_KEYS } from '../api/documentTypes';
import { documentStorageAPI } from '../api/documentStorage';
import './DocumentUploadStep.css';

const formatSize = (bytes) => {
  if (!bytes && bytes !== 0) return '';
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
};

export default function DocumentUploadStep({ applicationNumber, disabled, onContinue }) {
  const [filesByType, setFilesByType] = useState({});
  const [loading, setLoading] = useState(true);
  const [busyKey, setBusyKey] = useState(null);
  const [error, setError] = useState('');

  const refresh = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const byType = await documentStorageAPI.listDocumentsByType(applicationNumber);
      setFilesByType(byType);
    } catch {
      setError('Could not load documents. Check VITE_SUPABASE_URL / VITE_SUPABASE_ANON_KEY in .env.');
    } finally {
      setLoading(false);
    }
  }, [applicationNumber]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const handleUpload = async (docTypeKey, file) => {
    if (!file) return;
    setBusyKey(docTypeKey);
    setError('');
    try {
      await documentStorageAPI.uploadDocument(applicationNumber, docTypeKey, file);
      await refresh();
    } catch (err) {
      setError(err.message || `Failed to upload ${docTypeKey}.`);
    } finally {
      setBusyKey(null);
    }
  };

  const handleDelete = async (docTypeKey, storedFileName) => {
    setBusyKey(docTypeKey);
    setError('');
    try {
      await documentStorageAPI.deleteDocument(applicationNumber, storedFileName);
      await refresh();
    } catch (err) {
      setError(err.message || 'Failed to delete file.');
    } finally {
      setBusyKey(null);
    }
  };

  const handleView = async (storedFileName) => {
    try {
      const url = await documentStorageAPI.getSignedUrl(applicationNumber, storedFileName);
      window.open(url, '_blank', 'noopener,noreferrer');
    } catch {
      setError('Failed to open file.');
    }
  };

  const allRequiredUploaded = REQUIRED_DOCUMENT_KEYS.every((key) => filesByType[key]);

  if (loading) {
    return (
      <div className="doc-upload">
        <p className="doc-upload-loading">Loading documents...</p>
      </div>
    );
  }

  return (
    <div className="doc-upload">
      {error && <p className="doc-upload-error">{error}</p>}
      <div className="doc-upload-list">
        {DOCUMENT_TYPES.map((doc) => {
          const uploaded = filesByType[doc.key];
          const isBusy = busyKey === doc.key;
          return (
            <div key={doc.key} className="doc-upload-row">
              <div className="doc-upload-info">
                <span className="doc-upload-label">
                  {doc.label} {doc.required && <span className="doc-required">*</span>}
                </span>
                {uploaded ? (
                  <span className="doc-upload-file">
                    {uploaded.name.replace(/^.+?-\d{13}-/, '')} ({formatSize(uploaded.metadata?.size)})
                  </span>
                ) : (
                  <span className="doc-upload-missing">Not uploaded</span>
                )}
              </div>
              <div className="doc-upload-actions">
                {uploaded && (
                  <>
                    <button type="button" onClick={() => handleView(uploaded.name)} disabled={isBusy}>
                      View
                    </button>
                    {!disabled && (
                      <button type="button" onClick={() => handleDelete(doc.key, uploaded.name)} disabled={isBusy}>
                        Delete
                      </button>
                    )}
                  </>
                )}
                {!disabled && (
                  <label className="doc-upload-btn">
                    {isBusy ? 'Uploading...' : uploaded ? 'Replace' : 'Upload'}
                    <input
                      type="file"
                      accept={doc.accept}
                      disabled={isBusy}
                      onChange={(e) => handleUpload(doc.key, e.target.files[0])}
                      hidden
                    />
                  </label>
                )}
              </div>
            </div>
          );
        })}
      </div>
      {!disabled && (
        <button className="aw-next-btn" onClick={onContinue} disabled={!allRequiredUploaded}>
          {allRequiredUploaded ? 'Save & Continue' : 'Upload all required documents to continue'}
        </button>
      )}
    </div>
  );
}