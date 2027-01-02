import { useRef, useState } from "react";
import Avatar from "../Avatar";

interface AvatarUploadProps {
  firstName?: string;
  lastName?: string;
  src?: string;
  alt?: string;
  className?: string;
  inputRef?: React.RefObject<HTMLInputElement | null>;
  maxSizeMB?: number;
  onChange?: (file: File) => void;
}

export default function AvatarUpload({
  firstName = "",
  lastName = "",
  src,
  alt,
  className,
  inputRef,
  maxSizeMB = 5,
  onChange,
}: AvatarUploadProps) {
  const internalRef = useRef<HTMLInputElement>(null);
  const fileRef = inputRef ?? internalRef;
  const [preview, setPreview] = useState<string | undefined>();
  const [error, setError] = useState<string | null>(null);

  const handleChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;

    if (!file.type.startsWith("image/")) {
      setError("Only image files are allowed.");
      event.target.value = "";
      return;
    }

    if (file.size > maxSizeMB * 1024 * 1024) {
      setError(`Image must be smaller than ${maxSizeMB}MB.`);
      event.target.value = "";
      return;
    }

    setError(null);
    const reader = new FileReader();
    reader.onloadend = () => {
      setPreview(reader.result as string);
      onChange?.(file);
    };
    reader.readAsDataURL(file);
  };

  return (
    <div className="flex flex-col items-center gap-1.5">
      <input
        type="file"
        ref={fileRef}
        hidden
        accept="image/*"
        onChange={handleChange}
      />
      <Avatar
        src={preview ?? src}
        firstName={firstName}
        lastName={lastName}
        alt={alt}
        className={className}
        onClick={() => fileRef.current?.click()}
      />
      {error && (
        <span className="text-xs font-medium text-red-500">{error}</span>
      )}
    </div>
  );
}
