import apiClient from "./client";
import { API_ENDPOINTS } from "../constants/api";

export const authAPI = {
  login: (email, password) => {
    return apiClient.post(API_ENDPOINTS.LOGIN, {
      email,
      password,
    });
  },
};
