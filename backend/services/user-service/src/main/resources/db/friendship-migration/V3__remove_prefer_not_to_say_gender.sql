-- The removed option represents an unspecified gender.
UPDATE users SET gender = NULL WHERE gender = 'PREFER_NOT_TO_SAY';
