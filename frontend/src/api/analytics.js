import apiClient from "./client";
import { API_ENDPOINTS } from "../constants/api";

export const analyticsAPI = {
  getUtilizationAnalytics: (fromDate, toDate) => {
    return apiClient.get(API_ENDPOINTS.GET_UTILIZATION_ANALYTICS, {
      params: { fromDate, toDate },
    });
  },
};
