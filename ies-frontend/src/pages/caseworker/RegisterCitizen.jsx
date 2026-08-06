import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { citizenAPI } from '../../api/endpoints';
import './RegisterCitizen.css';

const initialForm = {
  fullName: '',
  email: '',
  phoneNumber: '',
  password: '',
  dob: '',
  gender: '',
  aadhaarNumber: '',
  address: '',
  city: '',
  state: '',
  pincode: '',
};

export default function RegisterCitizen() {
  const [form, setForm] = useState(initialForm);
  const [portalAccess, setPortalAccess] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const validate = () => {
    if (!form.fullName.trim()) return 'Full name is required.';
    if (!/^\d{10}$/.test(form.phoneNumber)) return 'Phone number must be exactly 10 digits.';
    if (!form.dob) return 'Date of birth is required.';
    if (!form.gender) return 'Please select a gender.';
    if (!form.aadhaarNumber.trim()) return 'Aadhaar number is required.';

    if (portalAccess) {
      if (!form.email.trim()) return 'Email is required when enabling portal access.';
      if (!form.password || form.password.length < 6) return 'Password must be at least 6 characters when enabling portal access.';
    }
    return '';
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    const validationError = validate();
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    try {
      const payload = { ...form, portalAccess };
      const res = await citizenAPI.registerByCaseWorker(payload);
      setSuccess(`Citizen registered successfully. Citizen Number: ${res.data.citizenNumber}`);
      setForm(initialForm);
      setPortalAccess(false);
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Please check the details.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="rc-page">
      <div className="rc-header">
        <h1>Register Citizen</h1>
        <p>Register a citizen who is unable to self-register online.</p>
      </div>

      {success && (
        <div className="rc-success">
          {success}
          <button className="rc-view-btn" onClick={() => navigate('/caseworker/citizens')}>
            View All Citizens
          </button>
        </div>
      )}
      {error && <div className="rc-error">{error}</div>}

      <div className="rc-card">
        <form className="rc-form" onSubmit={handleSubmit}>

          <div className="rc-section-title">Personal Details</div>
          <div className="rc-grid">
            <div className="form-group">
              <label htmlFor="fullName">Full Name</label>
              <input id="fullName" name="fullName" type="text" value={form.fullName} onChange={handleChange} placeholder="Enter full name" required />
            </div>

            <div className="form-group">
              <label htmlFor="dob">Date of Birth</label>
              <input id="dob" name="dob" type="date" value={form.dob} onChange={handleChange} required />
            </div>

            <div className="form-group">
              <label htmlFor="gender">Gender</label>
              <select id="gender" name="gender" value={form.gender} onChange={handleChange} required>
                <option value="">Select gender</option>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="aadhaarNumber">Aadhaar Number</label>
              <input id="aadhaarNumber" name="aadhaarNumber" type="text" value={form.aadhaarNumber} onChange={handleChange} placeholder="Government ID number" required />
            </div>
          </div>

          <div className="rc-section-title">Contact Details</div>
          <div className="rc-grid">
            <div className="form-group">
              <label htmlFor="phoneNumber">Phone Number</label>
              <input id="phoneNumber" name="phoneNumber" type="text" value={form.phoneNumber} onChange={handleChange} placeholder="10-digit phone number" required />
            </div>

            <div className="form-group">
              <label htmlFor="email">Email {portalAccess && <span className="rc-required">*</span>}</label>
              <input id="email" name="email" type="email" value={form.email} onChange={handleChange} placeholder="citizen@example.com" required={portalAccess} />
            </div>
          </div>

          <div className="rc-portal-toggle">
            <label className="rc-toggle-label">
              <input
                type="checkbox"
                checked={portalAccess}
                onChange={(e) => setPortalAccess(e.target.checked)}
              />
              <span>Grant portal access (citizen can log in online)</span>
            </label>
          </div>

          {portalAccess && (
            <div className="rc-grid">
              <div className="form-group">
                <label htmlFor="password">Set Password</label>
                <input id="password" name="password" type="password" value={form.password} onChange={handleChange} placeholder="At least 6 characters" required />
              </div>
            </div>
          )}

          <div className="rc-section-title">Address (Optional)</div>
          <div className="rc-grid">
            <div className="form-group rc-grid-full">
              <label htmlFor="address">Street Address</label>
              <input id="address" name="address" type="text" value={form.address} onChange={handleChange} placeholder="House no, street, area" />
            </div>

            <div className="form-group">
              <label htmlFor="city">City</label>
              <input id="city" name="city" type="text" value={form.city} onChange={handleChange} placeholder="City" />
            </div>

            <div className="form-group">
              <label htmlFor="state">State</label>
              <input id="state" name="state" type="text" value={form.state} onChange={handleChange} placeholder="State" />
            </div>

            <div className="form-group">
              <label htmlFor="pincode">Pincode</label>
              <input id="pincode" name="pincode" type="text" value={form.pincode} onChange={handleChange} placeholder="Postal code" />
            </div>
          </div>

          <button type="submit" className="rc-submit-btn" disabled={loading}>
            {loading ? 'Registering...' : 'Register Citizen'}
          </button>
        </form>
      </div>
    </div>
  );
}