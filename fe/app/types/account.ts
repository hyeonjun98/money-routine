export interface Account {
  id: number;
  accountNo: string;
  bankCode: string;
  bankName: string;
  accountName: string;
  balance: number;
  lastSyncedAt: string | null;
}

export interface AvailableAccount {
  accountNo: string;
  bankCode: string;
  bankName: string;
  accountName: string;
  balance: number;
}
