export const getInitials = (fullName) => {
  if (!fullName) return "";
  return fullName
    .split(" ")
    .map((name) => name[0])
    .join("")
    .toUpperCase();
};

export const validateEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
};

export const getErrorMessage = (error) => {
  if (typeof error === "string") {
    return error;
  }
  return (
    error?.response?.data?.message || error?.message || "An error occurred"
  );
};
