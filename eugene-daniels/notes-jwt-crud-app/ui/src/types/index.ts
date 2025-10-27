export interface User {
  id: number;
  fullName: string;
  email: string;
  createdAt: string;
  updatedAt: string;
}

export interface Note {
  id?: number;
  title: string;
  content: string;
  tags: string[];
  createdAt?: string;
  updatedAt?: string;
  deletedAt?: string;
  version?: number;
  userId?: number;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface SignUpRequest {
  fullName: string;
  email: string;
  password: string;
}

export interface LoginResponse {
  userId: number;
  email: string;
  fullName: string;
  token: string;
}

export interface RegisterResponse {
  userId: number;
  email: string;
  fullName: string;
}

export interface ApiResponse<T> {
  statusCode: number;
  statusMessage: string;
  data: T;
  errors?: Array<{ field: string; message: string }>;
  timestamp: string;
}

export interface PageNote {
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  size: number;
  content: Note[];
  number: number;
  numberOfElements: number;
  empty: boolean;
}
