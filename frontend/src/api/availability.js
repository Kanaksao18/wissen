import apiClient from "./client";
import { API_ENDPOINTS } from "../constants/api";

export const availabilityAPI = {
  getDailyAvailability: (date) => {
    return apiClient.get(API_ENDPOINTS.GET_DAILY_AVAILABILITY, {
      params: { date },
    });
  },

  getWeeklyAvailability: (startDate) => {
    return apiClient.get(API_ENDPOINTS.GET_WEEKLY_AVAILABILITY, {
      params: { startDate },
    });
  },
};
