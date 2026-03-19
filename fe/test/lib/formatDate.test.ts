import {
  formatDate,
  formatTime,
  formatYearMonth,
  getCurrentYearMonth,
  isCurrentOrPastMonth,
  nextYearMonth,
  prevYearMonth,
} from "@/app/lib/formatDate";

describe("formatYearMonth", () => {
  it("formats a yyyy-mm string for display", () => {
    expect(formatYearMonth("2026-03")).toBe("2026년 3월");
  });
});

describe("formatDate", () => {
  it("formats a date string with month and day", () => {
    expect(formatDate("2026-03-19")).toBe("03. 19.");
  });
});

describe("formatTime", () => {
  it("returns only hour and minute", () => {
    expect(formatTime("13:45:59")).toBe("13:45");
  });

  it("returns an empty string for a falsy value", () => {
    expect(formatTime("")).toBe("");
  });
});

describe("year-month navigation", () => {
  it("moves to the previous month across year boundaries", () => {
    expect(prevYearMonth("2026-01")).toBe("2025-12");
  });

  it("moves to the next month across year boundaries", () => {
    expect(nextYearMonth("2026-12")).toBe("2027-01");
  });
});

describe("current month helpers", () => {
  beforeEach(() => {
    jest.useFakeTimers();
    jest.setSystemTime(new Date(2026, 2, 19, 9, 0, 0));
  });

  it("returns the current year and month in yyyy-mm format", () => {
    expect(getCurrentYearMonth()).toBe("2026-03");
  });

  it("correctly checks whether a month is current or in the past", () => {
    expect(isCurrentOrPastMonth("2026-02")).toBe(true);
    expect(isCurrentOrPastMonth("2026-03")).toBe(true);
    expect(isCurrentOrPastMonth("2026-04")).toBe(false);
  });
});
