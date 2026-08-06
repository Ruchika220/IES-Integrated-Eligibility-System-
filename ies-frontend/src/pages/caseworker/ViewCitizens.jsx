import { useState, useEffect, useMemo } from 'react';
import { citizenAPI } from '../../api/endpoints';
import './ViewCitizens.css';

export default function ViewCitizens() {
  const [citizens, setCitizens] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [selectedCitizen, setSelectedCitizen] = useState(null);

  useEffect(() => {
    const fetchCitizens = async () => {
      setLoading(true);
      setError('');
      try {
        const res = await citizenAPI.getAllCitizens();
        setCitizens(res.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load citizens.');
      } finally {
        setLoading(false);
      }
    };
    fetchCitizens();
  }, []);

  const filteredCitizens = useMemo(() => {
    if (!search.trim()) return citizens;
    const q = search.toLowerCase();
    return citizens.filter(
      (c) =>
        c.fullName?.toLowerCase().includes(q) ||
        c.email?.toLowerCase().includes(q) ||
        c.phoneNumber?.includes(q) ||
        c.citizenNumber?.toLowerCase().includes(q)
    );
  }, [search, citizens]);

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
  };

  return (
    <div className="vc-page">
      <div className="vc-header">
        <div>
          <h1>Citizens</h1>
          <p>View all registered citizen profiles.</p>
        </div>
        <input
          type="text"
          className="vc-search"
          placeholder="Search by name, email, phone, or citizen number..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      {error && <div className="vc-error">{error}</div>}

      <div className="vc-table-card">
        {loading ? (
          <div className="vc-loading">Loading citizens...</div>
        ) : filteredCitizens.length === 0 ? (
          <div className="vc-empty">
            {search ? 'No citizens match your search.' : 'No citizens registered yet.'}
          </div>
        ) : (
          <table className="vc-table">
            <thead>
              <tr>
                <th>Citizen No.</th>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>City</th>
                <th>Portal Access</th>
                <th>Registered</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {filteredCitizens.map((citizen) => (
                <tr key={citizen.id}>
                  <td className="vc-mono">{citizen.citizenNumber}</td>
                  <td>{citizen.fullName}</td>
                  <td>{citizen.email || '—'}</td>
                  <td>{citizen.phoneNumber}</td>
                  <td>{citizen.city || '—'}</td>
                  <td>
                    <span className={citizen.portalAccess ? 'vc-tag vc-tag-yes' : 'vc-tag vc-tag-no'}>
                      {citizen.portalAccess ? 'Enabled' : 'Disabled'}
                    </span>
                  </td>
                  <td>{formatDate(citizen.createdAt)}</td>
                  <td>
                    <button className="vc-view-link" onClick={() => setSelectedCitizen(citizen)}>
                      View
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {selectedCitizen && (
        <div className="vc-modal-overlay" onClick={() => setSelectedCitizen(null)}>
          <div className="vc-modal" onClick={(e) => e.stopPropagation()}>
            <div className="vc-modal-header">
              <h2>{selectedCitizen.fullName}</h2>
              <button className="vc-modal-close" onClick={() => setSelectedCitizen(null)}>×</button>
            </div>

            <div className="vc-modal-body">
              <div className="vc-detail-row"><span>Citizen Number</span><span>{selectedCitizen.citizenNumber}</span></div>
              <div className="vc-detail-row"><span>Date of Birth</span><span>{formatDate(selectedCitizen.dob)}</span></div>
              <div className="vc-detail-row"><span>Gender</span><span>{selectedCitizen.gender}</span></div>
              <div className="vc-detail-row"><span>Aadhaar Number</span><span>{selectedCitizen.aadhaarNumber}</span></div>
              <div className="vc-detail-row"><span>Email</span><span>{selectedCitizen.email || '—'}</span></div>
              <div className="vc-detail-row"><span>Phone</span><span>{selectedCitizen.phoneNumber}</span></div>
              <div className="vc-detail-row"><span>Address</span><span>{selectedCitizen.address || 'Not provided'}</span></div>
              <div className="vc-detail-row"><span>City</span><span>{selectedCitizen.city || '—'}</span></div>
              <div className="vc-detail-row"><span>State</span><span>{selectedCitizen.state || '—'}</span></div>
              <div className="vc-detail-row"><span>Pincode</span><span>{selectedCitizen.pincode || '—'}</span></div>
              <div className="vc-detail-row"><span>Portal Access</span><span>{selectedCitizen.portalAccess ? 'Enabled' : 'Disabled'}</span></div>
              <div className="vc-detail-row"><span>Registered On</span><span>{formatDate(selectedCitizen.createdAt)}</span></div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}