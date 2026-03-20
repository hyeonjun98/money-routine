export interface Account {
  id: number;
  accountNo: string;
  bankCode: string;
  bankName: string;
  accountName: string;
  accountBalance: number;
  lastSyncedAt: string | null;
}
