import apiClient from "./client";
import { API_ENDPOINTS } from "../constants/api";

export const adminAPI = {
  getAllSeats: () => {
    return apiClient.get(API_ENDPOINTS.GET_ALL_SEATS);
  },

  getBookingsForDate: (date) => {
    return apiClient.get(API_ENDPOINTS.GET_ADMIN_BOOKINGS, {
      params: { date },
    });
  },

  getWeeklyAvailability: (startDate) => {
    return apiClient.get(API_ENDPOINTS.GET_ADMIN_WEEKLY_AVAILABILITY, {
      params: { startDate },
    });
  },
};
