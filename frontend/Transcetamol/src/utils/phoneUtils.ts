import { toast } from "react-toastify";
import { secureFetch } from "../services/api";

export async function checkOTP({
  code,
  phoneNumber,
}: {
  code: string;
  phoneNumber: string;
}) {
  try {
    const res = await secureFetch("/user/users/me/phone-verification/check", {
      method: "POST",
      body: JSON.stringify({ phoneNumber, code }),
    });
    if (res.verified === true) {
      toast.success("Phone number verified successfully");
      return true;
    }
    toast.error((await res.json()).message || "Invalid OTP");
    return false;
  } catch {
    toast.error("Invalid OTP");
    return false;
  }
}

export async function checkIsPhoneVerified() {
  try {
    const data = await secureFetch("/user/users/me/phone-verification", {
      method: "GET",
    });
    return data?.verified === true;
  } catch {
    return false;
  }
}
