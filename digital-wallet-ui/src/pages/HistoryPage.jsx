import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { clearWalletMessages, fetchWallet } from '../store/walletSlice';

// Transaction History page displaying all transactions newest first.
export default function HistoryPage() {
  const dispatch = useDispatch();
  const { transactions, loading, error } = useSelector((state) => state.wallet);

  useEffect(() => {
    dispatch(clearWalletMessages());
    dispatch(fetchWallet());
  }, [dispatch]);

  return (
    <div className="container">
      <div className="card">
        <div className="balance-header" style={{ marginBottom: '14px' }}>
          <h2 style={{ marginBottom: 0 }}>Transaction History</h2>
          <button
            className="btn"
            style={{ width: 'auto', padding: '7px 14px' }}
            onClick={() => dispatch(fetchWallet())}
            disabled={loading}
          >
            Refresh
          </button>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        {transactions.length === 0 ? (
          <p className="helper-text">No transactions yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Type</th>
                <th>Amount</th>
                <th>Fee</th>
                <th>Payment Method</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td>{tx.type}</td>
                  <td>₹{Number(tx.amount).toFixed(2)}</td>
                  <td>₹{Number(tx.fee).toFixed(2)}</td>
                  <td>{tx.paymentMethod}</td>
                  <td>{new Date(tx.createdAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
