export interface LoginRequest {
  email: string;
  password: string;
}

export interface SignupRequest {
  email: string;
  password: string;
  nickname: string;
}

export interface AuthResponse {
  accessToken: string;
  memberId: number;
  email: string;
  nickname: string;
}

export interface MemberInfo {
  memberId: number;
  email: string;
  nickname: string;
  profileUrl: string | null;
}
