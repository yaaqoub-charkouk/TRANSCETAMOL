-- Clear values that no longer have a supported gender option.
UPDATE users SET gender = NULL WHERE gender = 'OTHER';
