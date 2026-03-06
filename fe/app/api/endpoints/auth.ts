import apiClient from '../client';
import type { AuthResponse, LoginRequest, MemberInfo, SignupRequest } from '@/app/types/auth';

export const authApi = {
  login: async (data: LoginRequest): Promise<AuthResponse> => {
    const res = await apiClient.post('/api/v1/auth/login', data);
    return res.data.data;
  },

  signup: async (data: SignupRequest): Promise<AuthResponse> => {
    const res = await apiClient.post('/api/v1/auth/signup', data);
    return res.data.data;
  },

  logout: async (): Promise<void> => {
    await apiClient.post('/api/v1/auth/logout');
  },

  getMe: async (): Promise<MemberInfo> => {
    const res = await apiClient.get('/api/v1/members/me');
    return res.data.data;
  },
};
