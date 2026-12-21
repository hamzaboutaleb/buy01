import { AccountRole } from '../../../core/session/session.service';

export interface Profile {
  id: string;
  /** Null for accounts created before names were collected. */
  name: string | null;
  email: string;
  role: AccountRole;
  avatarUrl: string | null;
}
