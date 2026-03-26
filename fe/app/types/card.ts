export interface Card {
  id: number;
  cardNo: string;
  cardName: string;
  cardIssuer: string;
  expiryDate: string;
  lastSyncedAt: string | null;
}

export interface AvailableCard {
  cardNo: string;
  cardName: string;
  cardIssuerName: string;
  cardExpiryDate: string;
}
