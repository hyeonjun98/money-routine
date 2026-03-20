export interface Card {
  id: number;
  cardNo: string;
  cardName: string;
  cardIssuer: string;
  withdrawalAccountNo: string;
  cardExpiryDate: string;
  lastSyncedAt: string | null;
}
