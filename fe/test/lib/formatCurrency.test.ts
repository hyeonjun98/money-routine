import {
  formatChangePercent,
  formatCurrency,
  formatCurrencyShort,
} from "@/app/lib/formatCurrency";

describe("formatCurrency", () => {
  it("formats a full currency amount in KRW", () => {
    expect(formatCurrency(1234567)).toBe("1,234,567원");
  });
});

describe("formatCurrencyShort", () => {
  it("formats values below ten-thousand without shortening", () => {
    expect(formatCurrencyShort(9999)).toBe("9,999원");
  });

  it("formats exact ten-thousand units as 만원", () => {
    expect(formatCurrencyShort(10000)).toBe("1만원");
  });

  it("keeps the remainder when shortening", () => {
    expect(formatCurrencyShort(12345)).toBe("1만 2,345원");
  });
});

describe("formatChangePercent", () => {
  it("adds a plus sign for positive values", () => {
    expect(formatChangePercent(12.34)).toBe("+12.3%");
  });

  it("keeps zero and negative values unprefixed", () => {
    expect(formatChangePercent(0)).toBe("0.0%");
    expect(formatChangePercent(-0.44)).toBe("-0.4%");
  });
});
