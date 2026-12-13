import { configureStore } from '@reduxjs/toolkit';
import authReducer from './authSlice';
import walletReducer from './walletSlice';

// Combines auth and wallet slices into the main Redux store.
export const store = configureStore({
  reducer: {
    auth: authReducer,
    wallet: walletReducer,
  },
});
