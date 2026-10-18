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
    const res = await secureFetch("/user/users/me/phone-verification", {
      method: "GET",
    });
    const data = await res.json();
    if (!res.ok) {
      toast.error(
        (await res.json()).message || "Failed to check phone number status",
      );
      return false;
    }
    if (data.verified) {
      return true;
    }
    return false;
  } catch {
    return false;
  }
}
