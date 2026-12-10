import { AccountRole } from './register.model';

export interface Profile {
  id: string;
  email: string;
  role: AccountRole;
  avatarUrl: string | null;
}
