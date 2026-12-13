import { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { addMoney, clearWalletMessages, fetchWallet, withdrawMoney } from '../store/walletSlice';

// Dashboard showing current balance, role badge, Add Money, and Withdraw to Bank forms.
export default function DashboardPage() {
  const [addAmount, setAddAmount] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [withdrawAmount, setWithdrawAmount] = useState('');

  const dispatch = useDispatch();
  const role = useSelector((state) => state.auth.role);
  const { balance, loading, error, message } = useSelector((state) => state.wallet);

  useEffect(() => {
    dispatch(clearWalletMessages());
    dispatch(fetchWallet());
  }, [dispatch]);

  const handleAddMoney = async (e) => {
    e.preventDefault();
    const res = await dispatch(addMoney({ amount: Number(addAmount), paymentMethod }));
    if (addMoney.fulfilled.match(res)) setAddAmount('');
  };

  const handleWithdraw = async (e) => {
    e.preventDefault();
    const res = await dispatch(withdrawMoney({ amount: Number(withdrawAmount) }));
    if (withdrawMoney.fulfilled.match(res)) setWithdrawAmount('');
  };

  return (
    <div className="container">
      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      <div className="card balance-header">
        <div>
          <div className="helper-text">Current Wallet Balance</div>
          <div className="balance-amount">₹{Number(balance).toFixed(2)}</div>
        </div>
        <span className={`badge ${role === 'PRO' ? 'badge-pro' : 'badge-regular'}`}>
          {role || 'REGULAR'}
        </span>
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Add Money</h3>
          <form onSubmit={handleAddMoney}>
            <div className="form-group">
              <label>Amount (₹)</label>
              <input
                type="number"
                step="0.01"
                min="0.01"
                value={addAmount}
                onChange={(e) => setAddAmount(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label>Payment Method</label>
              <select value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
                <option value="CARD">CARD</option>
                <option value="UPI">UPI</option>
                <option value="BANK">BANK</option>
              </select>
            </div>
            <button className="btn" type="submit" disabled={loading}>
              Add Money
            </button>
          </form>
        </div>

        <div className="card">
          <h3>Withdraw to Bank</h3>
          <p className="helper-text">
            {role === 'PRO'
              ? 'PRO tier: Unlimited daily withdrawal, 0.75% fee'
              : 'REGULAR tier: Max ₹20,000 / 24h, 1% fee'}
          </p>
          <form onSubmit={handleWithdraw}>
            <div className="form-group">
              <label>Amount (₹)</label>
              <input
                type="number"
                step="0.01"
                min="0.01"
                value={withdrawAmount}
                onChange={(e) => setWithdrawAmount(e.target.value)}
                required
              />
            </div>
            <button className="btn" type="submit" disabled={loading}>
              Withdraw
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
