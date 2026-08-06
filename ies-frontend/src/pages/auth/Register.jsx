import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { citizenAPI } from '../../api/endpoints';
import './Login.css';
import './Register.css';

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

export default function Register() {
  const [form, setForm] = useState(initialForm);
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const validate = () => {
    if (form.password !== confirmPassword) return 'Passwords do not match.';
    if (form.password.length < 6) return 'Password must be at least 6 characters.';
    if (!/^\d{10}$/.test(form.phoneNumber)) return 'Phone number must be exactly 10 digits.';
    if (!form.dob) return 'Date of birth is required.';
    if (!form.gender) return 'Please select a gender.';
    if (!form.aadhaarNumber.trim()) return 'Aadhaar number is required.';
    return '';
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const validationError = validate();
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    try {
      // portalAccess is always true for self-registration
      await citizenAPI.selfRegister({ ...form, portalAccess: true });
      navigate('/login', { state: { registered: true } });
    } catch (err) {
      const msg = err.response?.data?.message || 'Registration failed. Please check your details.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-page">
      <div className="register-card">
        <div className="login-header">
          <h1 className="login-title">Create Citizen Account</h1>
          <p className="login-subtitle">Register to apply for benefit plans</p>
        </div>

        {error && <div className="login-error">{error}</div>}

        <form className="register-form" onSubmit={handleSubmit}>

          <div className="register-section-title">Personal Details</div>
          <div className="register-grid">
            <div className="form-group">
              <label htmlFor="fullName">Full Name</label>
              <input id="fullName" name="fullName" type="text" value={form.fullName} onChange={handleChange} placeholder="Enter your full name" required />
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

          <div className="register-section-title">Contact & Login</div>
          <div className="register-grid">
            <div className="form-group">
              <label htmlFor="email">Email</label>
              <input id="email" name="email" type="email" value={form.email} onChange={handleChange} placeholder="you@example.com" required />
            </div>

            <div className="form-group">
              <label htmlFor="phoneNumber">Phone Number</label>
              <input id="phoneNumber" name="phoneNumber" type="text" value={form.phoneNumber} onChange={handleChange} placeholder="10-digit phone number" required />
            </div>

            <div className="form-group">
              <label htmlFor="password">Password</label>
              <input id="password" name="password" type="password" value={form.password} onChange={handleChange} placeholder="At least 6 characters" required />
            </div>

            <div className="form-group">
              <label htmlFor="confirmPassword">Confirm Password</label>
              <input id="confirmPassword" type="password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)} placeholder="Re-enter your password" required />
            </div>
          </div>

          <div className="register-section-title">Address (Optional)</div>
          <div className="register-grid">
            <div className="form-group register-grid-full">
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

          <button type="submit" className="login-submit-btn" disabled={loading}>
            {loading ? 'Creating account...' : 'Create Account'}
          </button>
        </form>

        <p className="login-register-hint">
          Already have an account? <Link to="/login">Sign in</Link>
        </p>
      </div>
    </div>
  );
}