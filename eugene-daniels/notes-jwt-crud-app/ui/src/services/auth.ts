import {
  ApiResponse,
  LoginRequest,
  LoginResponse,
  SignUpRequest,
  RegisterResponse,
} from '../types';
import { apiRequest, setAuthToken, removeAuthToken } from './api';

export const authService = {
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    const response = await apiRequest<ApiResponse<LoginResponse>>(
      '/api/auth/login',
      {
        method: 'POST',
        body: JSON.stringify(credentials),
      }
    );
    setAuthToken(response.data.token);
    return response.data;
  },

  async signup(data: SignUpRequest): Promise<RegisterResponse> {
    const response = await apiRequest<ApiResponse<RegisterResponse>>(
      '/api/auth/signup',
      {
        method: 'POST',
        body: JSON.stringify(data),
      }
    );
    return response.data;
  },

  logout(): void {
    removeAuthToken();
  },
};
