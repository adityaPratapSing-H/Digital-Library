import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { clearWalletMessages, fetchWallet, transferMoney } from '../store/walletSlice';

// Send Money page for P2P transfers by recipient email.
export default function SendMoneyPage() {
  const [recipientEmail, setRecipientEmail] = useState('');
  const [amount, setAmount] = useState('');

  const dispatch = useDispatch();
  const { balance, loading, error, message } = useSelector((state) => state.wallet);

  useEffect(() => {
    dispatch(clearWalletMessages());
    dispatch(fetchWallet());
  }, [dispatch]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const res = await dispatch(transferMoney({ recipientEmail, amount: Number(amount) }));
    if (transferMoney.fulfilled.match(res)) {
      setRecipientEmail('');
      setAmount('');
    }
  };

  return (
    <div className="container">
      <div className="card" style={{ maxWidth: '480px', margin: '0 auto' }}>
        <h2>Send Money (P2P)</h2>
        <p className="helper-text">
          Available Balance: ₹{Number(balance).toFixed(2)} — Earn ₹5–₹50 cashback via Kafka!
        </p>
        {error && <div className="alert alert-error">{error}</div>}
        {message && <div className="alert alert-success">{message}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Recipient Email</label>
            <input
              type="email"
              value={recipientEmail}
              onChange={(e) => setRecipientEmail(e.target.value)}
              required
            />
          </div>
          <div className="form-group">
            <label>Amount (₹)</label>
            <input
              type="number"
              step="0.01"
              min="0.01"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
            />
          </div>
          <button className="btn" type="submit" disabled={loading}>
            {loading ? 'Sending...' : 'Send Money'}
          </button>
        </form>
      </div>
    </div>
  );
}
