import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import api from '../api/axios';
import { logout } from './authSlice';

// Fetches the user's current balance, role, and transaction history.
export const fetchWallet = createAsyncThunk(
  'wallet/fetchWallet',
  async (_, { rejectWithValue }) => {
    try {
      const { data } = await api.get('/wallet');
      return data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.error || 'Failed to load wallet');
    }
  }
);

// Adds money to the wallet using CARD, UPI, or BANK and refreshes wallet state.
export const addMoney = createAsyncThunk(
  'wallet/addMoney',
  async ({ amount, paymentMethod }, { dispatch, rejectWithValue }) => {
    try {
      const { data } = await api.post('/wallet/add-money', { amount, paymentMethod });
      dispatch(fetchWallet());
      return data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.error || 'Failed to add money');
    }
  }
);

// Transfers money to another user by email and refreshes wallet state.
export const transferMoney = createAsyncThunk(
  'wallet/transferMoney',
  async ({ recipientEmail, amount }, { dispatch, rejectWithValue }) => {
    try {
      const { data } = await api.post('/wallet/transfer', { recipientEmail, amount });
      dispatch(fetchWallet());
      return data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.error || 'Transfer failed');
    }
  }
);

// Withdraws money to a bank account and refreshes wallet state.
export const withdrawMoney = createAsyncThunk(
  'wallet/withdrawMoney',
  async ({ amount }, { dispatch, rejectWithValue }) => {
    try {
      const { data } = await api.post('/wallet/withdraw', { amount });
      dispatch(fetchWallet());
      return data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.error || 'Withdrawal failed');
    }
  }
);

const initialState = {
  balance: 0,
  transactions: [],
  loading: false,
  error: null,
  message: null,
};

const walletSlice = createSlice({
  name: 'wallet',
  initialState,
  reducers: {
    // Clears feedback banners when switching pages or starting a new action.
    clearWalletMessages: (state) => {
      state.error = null;
      state.message = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchWallet.pending, (state) => {
        state.loading = true;
      })
      .addCase(fetchWallet.fulfilled, (state, action) => {
        state.loading = false;
        state.balance = action.payload.balance;
        state.transactions = action.payload.transactions || [];
      })
      .addCase(fetchWallet.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      .addCase(logout, () => initialState);

    // Handle shared pending/fulfilled/rejected states for wallet mutations.
    for (const thunk of [addMoney, transferMoney, withdrawMoney]) {
      builder
        .addCase(thunk.pending, (state) => {
          state.loading = true;
          state.error = null;
          state.message = null;
        })
        .addCase(thunk.fulfilled, (state, action) => {
          state.loading = false;
          state.balance = action.payload.balance;
          state.message = action.payload.message;
        })
        .addCase(thunk.rejected, (state, action) => {
          state.loading = false;
          state.error = action.payload;
        });
    }
  },
});

export const { clearWalletMessages } = walletSlice.actions;
export default walletSlice.reducer;
