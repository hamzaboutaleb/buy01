export type AccountRole = 'CLIENT' | 'SELLER';

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  role: AccountRole;
}

export interface RegisterResponse {
  id: string;
  name: string;
  email: string;
  role: AccountRole;
}
