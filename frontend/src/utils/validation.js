export const validateEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
};

export const validatePassword = (password) => {
  return password.length >= 6;
};

export const validateForm = (formData, rules) => {
  const errors = {};

  Object.keys(rules).forEach((field) => {
    const rule = rules[field];
    const value = formData[field];

    if (rule.required && (!value || value.trim() === "")) {
      errors[field] = rule.requiredMessage || `${field} is required`;
    } else if (value && rule.type === "email" && !validateEmail(value)) {
      errors[field] = rule.invalidMessage || "Invalid email format";
    } else if (value && rule.minLength && value.length < rule.minLength) {
      errors[field] =
        rule.minMessage ||
        `${field} must be at least ${rule.minLength} characters`;
    } else if (value && rule.maxLength && value.length > rule.maxLength) {
      errors[field] =
        rule.maxMessage ||
        `${field} must not exceed ${rule.maxLength} characters`;
    } else if (value && rule.pattern && !rule.pattern.test(value)) {
      errors[field] = rule.patternMessage || `${field} format is invalid`;
    }
  });

  return errors;
};

export const isFormValid = (errors) => {
  return Object.keys(errors).length === 0;
};
