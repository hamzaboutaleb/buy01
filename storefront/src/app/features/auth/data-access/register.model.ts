export type AccountRole = 'CLIENT' | 'SELLER';

export interface RegisterRequest {
  email: string;
  password: string;
  role: AccountRole;
}

export interface RegisterResponse {
  id: string;
  email: string;
  role: AccountRole;
}
