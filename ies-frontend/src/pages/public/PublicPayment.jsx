import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { paymentAPI } from '../../api/endpoints';
import './PublicPayment.css';

export default function PublicPayment() {
  const { paymentToken } = useParams();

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
      setError(err.response?.data?.message || 'Payment failed. Please try again or contact support.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="pp-page">
      <div className="pp-card">
        <div className="pp-brand">Integrated Eligibility System</div>

        {result ? (
          <div className="pp-success">
            <h2>Payment Successful</h2>
            <div className="pp-detail-row"><span>Application</span><span>{result.applicationNumber}</span></div>
            <div className="pp-detail-row"><span>Amount Paid</span><span>₹{result.processingFee}</span></div>
            <div className="pp-detail-row"><span>Payment Method</span><span>{result.paymentMethod?.replace('_', ' ')}</span></div>
            <div className="pp-detail-row"><span>Bank Reference</span><span>{result.bankTransactionReference}</span></div>
            <p className="pp-close-note">You may now close this page. Log in to the portal to check your application status.</p>
          </div>
        ) : (
          <>
            <div className="pp-header">
              <h1>Complete Payment</h1>
              <p>Pay the processing fee to continue your application.</p>
            </div>

            {error && <div className="pp-error">{error}</div>}

            <div className="pp-mode-tabs">
              <button
                type="button"
                className={mode === 'UPI' ? 'pp-mode-tab pp-mode-active' : 'pp-mode-tab'}
                onClick={() => setMode('UPI')}
              >
                UPI
              </button>
              <button
                type="button"
                className={mode === 'NET_BANKING' ? 'pp-mode-tab pp-mode-active' : 'pp-mode-tab'}
                onClick={() => setMode('NET_BANKING')}
              >
                Net Banking
              </button>
            </div>

            <form className="pp-form" onSubmit={handleSubmit}>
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

              <button type="submit" className="pp-submit-btn" disabled={submitting}>
                {submitting ? 'Processing Payment...' : 'Pay Now'}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
  );
}