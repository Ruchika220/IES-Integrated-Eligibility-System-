import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { paymentAPI } from '../../api/endpoints';
import './CompletePayment.css';

export default function CompletePayment() {
  const { paymentToken } = useParams();
  const navigate = useNavigate();

  const [mode, setMode] = useState('UPI');
  const [senderUpiId, setSenderUpiId] = useState('');
  const [upiPin, setUpiPin] = useState('');
  const [accountNumber, setAccountNumber] = useState('');

  const [error, setError] = useState('');
  const [result, setResult] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);

    try {
      const payload = mode === 'UPI'
        ? { paymentMode: 'UPI', senderUpiId, upiPin }
        : { paymentMode: 'NET_BANKING', accountNumber };

      const res = await paymentAPI.completePayment(paymentToken, payload);
      setResult(res.data.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Payment failed. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  if (result) {
    return (
      <div className="cp-page">
        <div className="cp-card cp-success-card">
          <h2>Payment Successful</h2>
          <div className="cp-detail-row"><span>Application</span><span>{result.applicationNumber}</span></div>
          <div className="cp-detail-row"><span>Amount Paid</span><span>₹{result.processingFee}</span></div>
          <div className="cp-detail-row"><span>Payment Method</span><span>{result.paymentMethod?.replace('_', ' ')}</span></div>
          <div className="cp-detail-row"><span>Bank Reference</span><span>{result.bankTransactionReference}</span></div>
          <button className="cp-submit-btn" onClick={() => navigate('/citizen/applications')}>
            Back to My Applications
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="cp-page">
      <div className="cp-card">
        <div className="cp-header">
          <h1>Complete Payment</h1>
          <p>Pay the processing fee to continue your application.</p>
        </div>

        {error && <div className="cp-error">{error}</div>}

        <div className="cp-mode-tabs">
          <button
            type="button"
            className={mode === 'UPI' ? 'cp-mode-tab cp-mode-active' : 'cp-mode-tab'}
            onClick={() => setMode('UPI')}
          >
            UPI
          </button>
          <button
            type="button"
            className={mode === 'NET_BANKING' ? 'cp-mode-tab cp-mode-active' : 'cp-mode-tab'}
            onClick={() => setMode('NET_BANKING')}
          >
            Net Banking
          </button>
        </div>

        <form className="cp-form" onSubmit={handleSubmit}>
          {mode === 'UPI' ? (
            <>
              <div className="form-group">
                <label>Your UPI ID</label>
                <input
                  type="text"
                  value={senderUpiId}
                  onChange={(e) => setSenderUpiId(e.target.value)}
                  placeholder="yourname@bank"
                  required
                />
              </div>
              <div className="form-group">
                <label>UPI PIN</label>
                <input
                  type="password"
                  value={upiPin}
                  onChange={(e) => setUpiPin(e.target.value)}
                  placeholder="Enter UPI PIN"
                  required
                />
              </div>
            </>
          ) : (
            <div className="form-group">
              <label>Bank Account Number</label>
              <input
                type="text"
                value={accountNumber}
                onChange={(e) => setAccountNumber(e.target.value)}
                placeholder="Enter your account number"
                required
              />
            </div>
          )}

          <button type="submit" className="cp-submit-btn" disabled={submitting}>
            {submitting ? 'Processing Payment...' : 'Pay Now'}
          </button>
        </form>
      </div>
    </div>
  );
}