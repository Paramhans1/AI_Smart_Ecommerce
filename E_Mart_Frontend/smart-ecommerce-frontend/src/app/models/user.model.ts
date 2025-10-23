export interface User {
  id: number;
  username: string;
  email: string;
  role: 'ADMIN' | 'CUSTOMER' | 'SUPPORT_AGENT';
  createdAt?: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  role: 'ADMIN' | 'CUSTOMER' | 'SUPPORT_AGENT';
}

export interface JwtResponse {
  token: string;
  type: string;
  id: number;
  username: string;
  email: string;
  role: 'ADMIN' | 'CUSTOMER' | 'SUPPORT_AGENT';
}