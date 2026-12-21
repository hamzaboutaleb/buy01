import { AccountRole } from '../../../core/session/session.service';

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
