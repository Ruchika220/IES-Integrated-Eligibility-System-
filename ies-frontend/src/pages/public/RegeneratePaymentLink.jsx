import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { paymentAPI } from '../../api/endpoints';
import './PublicPayment.css';

export default function RegeneratePaymentLink() {
  const { applicationNumber } = useParams();
  const [status, setStatus] = useState('loading'); // loading | success | error
  const [error, setError] = useState('');

  useEffect(() => {
    const regenerate = async () => {
      try {
        await paymentAPI.regeneratePaymentLink(applicationNumber);
        setStatus('success');
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to generate a new payment link.');
        setStatus('error');
      }
    };
    regenerate();
  }, [applicationNumber]);

  return (
    <div className="pp-page">
      <div className="pp-card">
        <div className="pp-brand">Integrated Eligibility System</div>

        {status === 'loading' && (
          <div className="pp-header">
            <h1>Generating New Payment Link...</h1>
            <p>Please wait a moment.</p>
          </div>
        )}

        {status === 'success' && (
          <div className="pp-success">
            <h2>New Link Sent</h2>
            <p className="pp-close-note">
              A fresh payment link for application <strong>{applicationNumber}</strong> has been emailed to you.
              Please check your inbox and use the new link to complete your payment.
            </p>
          </div>
        )}

        {status === 'error' && (
          <div className="pp-header">
            <h1>Something Went Wrong</h1>
            <div className="pp-error">{error}</div>
            <p className="pp-close-note">
              If this problem continues, please log in to the portal and use the "Pay Now" button
              on your application, or contact support.
            </p>
            <Link to="/login" className="pp-submit-btn" style={{ display: 'inline-block', textAlign: 'center', textDecoration: 'none', marginTop: '16px' }}>
              Go to Login
            </Link>
          </div>
        )}
      </div>
    </div>
  );
}