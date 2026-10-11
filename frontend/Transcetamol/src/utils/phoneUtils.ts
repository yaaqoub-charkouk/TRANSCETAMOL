import { secureFetch } from "../services/api";

export async function checkOTP({ code }: { code: string }) {
  try {
    const res = await secureFetch("/user/users/me/phone-verification/check", {
      method: "POST",
      body: JSON.stringify({ code: code }),
    });
    if (!res.ok) {
      return false;
    }
    return true;
  } catch {
    return false;
  }
}

export async function checkIsPhoneVerified() {
  try {
    const res = await secureFetch("/user/users/me/phone-verification", {
      method: "GET",
    });
    if (!res.ok) {
      return false;
    }
    const data = await res.json();
    if (data.verified) {
      return true;
    }
    return false;
  } catch {
    return false;
  }
}
