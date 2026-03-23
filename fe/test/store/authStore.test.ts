/** @jest-environment jsdom */

import { useAuthStore } from "@/app/store/authStore";
import type { MemberInfo } from "@/app/types/auth";

const member: MemberInfo = {
  memberId: 1,
  email: "tester@example.com",
  nickname: "tester",
  profileUrl: null,
};

describe("useAuthStore", () => {
  beforeEach(() => {
    localStorage.clear();
    useAuthStore.setState({
      accessToken: null,
      member: null,
      isLoggedIn: false,
      setAuth: useAuthStore.getState().setAuth,
      clearAuth: useAuthStore.getState().clearAuth,
    });
    useAuthStore.persist.clearStorage();
  });

  it("stores auth data in state and localStorage", () => {
    useAuthStore.getState().setAuth("token-123", member);

    expect(useAuthStore.getState().accessToken).toBe("token-123");
    expect(useAuthStore.getState().member).toEqual(member);
    expect(useAuthStore.getState().isLoggedIn).toBe(true);
    expect(localStorage.getItem("accessToken")).toBe("token-123");
  });

  it("clears auth data from state and localStorage", () => {
    useAuthStore.getState().setAuth("token-123", member);
    useAuthStore.getState().clearAuth();

    expect(useAuthStore.getState().accessToken).toBeNull();
    expect(useAuthStore.getState().member).toBeNull();
    expect(useAuthStore.getState().isLoggedIn).toBe(false);
    expect(localStorage.getItem("accessToken")).toBeNull();
  });
});
