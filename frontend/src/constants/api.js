export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8083/api";

export const API_ENDPOINTS = {
  // Auth
  LOGIN: "/auth/login",

  // Bookings
  BOOK_SEAT: "/bookings",
  RELEASE_SEAT: "/bookings/release",
  GET_MY_BOOKINGS: "/bookings/my",

  // Availability
  GET_DAILY_AVAILABILITY: "/availability/daily",
  GET_WEEKLY_AVAILABILITY: "/availability/weekly",

  // Admin
  GET_ALL_SEATS: "/admin/seats",
  GET_ADMIN_BOOKINGS: "/admin/bookings",
  GET_ADMIN_WEEKLY_AVAILABILITY: "/admin/availability/weekly",

  // Analytics
  GET_UTILIZATION_ANALYTICS: "/analytics/utilization",
};
