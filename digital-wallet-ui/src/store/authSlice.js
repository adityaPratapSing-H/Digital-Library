import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import api from '../api/axios';

// Authenticates an existing user and saves their JWT token and role.
export const loginUser = createAsyncThunk(
  'auth/login',
  async (credentials, { rejectWithValue }) => {
    try {
      const { data } = await api.post('/auth/login', credentials);
      return { token: data.token, role: data.role, user: credentials.email.trim().toLowerCase() };
    } catch (err) {
      return rejectWithValue(err.response?.data?.error || 'Login failed');
    }
  }
);

// Registers a new user (with a ₹0 wallet) and saves their JWT token and role.
export const registerUser = createAsyncThunk(
  'auth/register',
  async (payload, { rejectWithValue }) => {
    try {
      const { data } = await api.post('/auth/register', payload);
      return { token: data.token, role: data.role, user: payload.email.trim().toLowerCase() };
    } catch (err) {
      return rejectWithValue(err.response?.data?.error || 'Registration failed');
    }
  }
);

const initialState = {
  token: localStorage.getItem('token') || null,
  user: localStorage.getItem('user') || null,
  role: localStorage.getItem('role') || null,
  loading: false,
  error: null,
};

// Persists auth details to both Redux state and localStorage.
const handleAuthSuccess = (state, action) => {
  state.loading = false;
  state.token = action.payload.token;
  state.user = action.payload.user;
  state.role = action.payload.role;
  localStorage.setItem('token', action.payload.token);
  localStorage.setItem('user', action.payload.user);
  localStorage.setItem('role', action.payload.role);
};

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    // Clears the JWT token and user info on logout.
    logout: (state) => {
      state.token = null;
      state.user = null;
      state.role = null;
      state.error = null;
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      localStorage.removeItem('role');
    },
    // Clears any previous authentication error message.
    clearAuthError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(loginUser.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(loginUser.fulfilled, handleAuthSuccess)
      .addCase(loginUser.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      .addCase(registerUser.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(registerUser.fulfilled, handleAuthSuccess)
      .addCase(registerUser.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  },
});

export const { logout, clearAuthError } = authSlice.actions;
export default authSlice.reducer;
