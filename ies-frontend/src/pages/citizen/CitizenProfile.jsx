import { useState, useEffect } from 'react';
import { citizenAPI } from '../../api/endpoints';
import './Profile.css';

export default function CitizenProfile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const res = await citizenAPI.getMyProfile();
        setProfile(res.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load your profile.');
      } finally {
        setLoading(false);
      }
    };
    fetchProfile();
  }, []);

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', { year: 'numeric', month: 'long', day: 'numeric' });
  };

  if (loading) {
    return <div className="profile-page"><p className="profile-loading">Loading your profile...</p></div>;
  }

  if (error) {
    return <div className="profile-page"><div className="profile-error">{error}</div></div>;
  }

  return (
    <div className="profile-page">
      <div className="profile-header">
        <div className="profile-avatar-large">
          {profile?.fullName ? profile.fullName.charAt(0).toUpperCase() : 'C'}
        </div>
        <div>
          <h1>{profile?.fullName}</h1>
          <p className="profile-citizen-number">Citizen Number: {profile?.citizenNumber}</p>
        </div>
      </div>

      <div className="profile-card">
        <h3 className="profile-section-title">Personal Details</h3>
        <div className="profile-grid">
          <div className="profile-field">
            <span className="profile-label">Date of Birth</span>
            <span className="profile-value">{formatDate(profile?.dob)}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">Gender</span>
            <span className="profile-value">{profile?.gender || '—'}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">Aadhaar Number</span>
            <span className="profile-value">{profile?.aadhaarNumber || '—'}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">Portal Access</span>
            <span className="profile-value">{profile?.portalAccess ? 'Enabled' : 'Disabled'}</span>
          </div>
        </div>
      </div>

      <div className="profile-card">
        <h3 className="profile-section-title">Contact Information</h3>
        <div className="profile-grid">
          <div className="profile-field">
            <span className="profile-label">Email</span>
            <span className="profile-value">{profile?.email || '—'}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">Phone Number</span>
            <span className="profile-value">{profile?.phoneNumber || '—'}</span>
          </div>
        </div>
      </div>

      <div className="profile-card">
        <h3 className="profile-section-title">Address</h3>
        <div className="profile-grid">
          <div className="profile-field profile-field-full">
            <span className="profile-label">Street Address</span>
            <span className="profile-value">{profile?.address || 'Not provided'}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">City</span>
            <span className="profile-value">{profile?.city || '—'}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">State</span>
            <span className="profile-value">{profile?.state || '—'}</span>
          </div>
          <div className="profile-field">
            <span className="profile-label">Pincode</span>
            <span className="profile-value">{profile?.pincode || '—'}</span>
          </div>
        </div>
      </div>

      <div className="profile-card">
        <h3 className="profile-section-title">Account Info</h3>
        <div className="profile-grid">
          <div className="profile-field">
            <span className="profile-label">Registered On</span>
            <span className="profile-value">{formatDate(profile?.createdAt)}</span>
          </div>
        </div>
      </div>
    </div>
  );
}