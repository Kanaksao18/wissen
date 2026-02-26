import apiClient from "./client";
import { API_ENDPOINTS } from "../constants/api";

export const bookingsAPI = {
  bookSeat: (seatId, bookingDate) => {
    return apiClient.post(API_ENDPOINTS.BOOK_SEAT, {
      seatId,
      bookingDate,
    });
  },

  releaseSeat: (bookingId) => {
    return apiClient.delete(API_ENDPOINTS.RELEASE_SEAT, {
      data: { bookingId },
    });
  },

  getMyBookings: (fromDate, toDate) => {
    const params = new URLSearchParams();
    if (fromDate) params.append("from", fromDate);
    if (toDate) params.append("to", toDate);
    const queryString = params.toString();
    return apiClient.get(
      `${API_ENDPOINTS.GET_MY_BOOKINGS}${queryString ? "?" + queryString : ""}`,
    );
  },
};
