import { useState, useEffect } from "react";
import { Header } from "../components/common/Header";
import { Card } from "../components/ui/Card";
import { LoadingSpinner } from "../components/common/Loading";
import { useAsync } from "../hooks/useAsync";
import { adminAPI } from "../api/admin";
import { formatDate } from "../utils/dateUtils";

export const AdminPage = () => {
  const [selectedDate, setSelectedDate] = useState(
    new Date().toISOString().split("T")[0],
  );

  const seatsAsync = useAsync(() => adminAPI.getAllSeats(), true);
  const bookingsAsync = useAsync(
    (date) => adminAPI.getBookingsForDate(date),
    false,
  );

  useEffect(() => {
    bookingsAsync.execute(selectedDate);
  }, [selectedDate]);

  const seats = seatsAsync.data?.data || [];
  const bookings = bookingsAsync.data?.data || [];

  const stats = {
    totalSeats: seats.length,
    activeSeat: seats.filter((s) => s.isActive).length,
    bookedSeats: bookings.length,
    availableSeats: seats.filter((s) => s.isActive).length - bookings.length,
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">
          Admin Dashboard
        </h1>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
          <Card>
            <div className="text-center">
              <p className="text-gray-600 text-sm mb-1">Total Seats</p>
              <p className="text-3xl font-bold text-gray-900">
                {stats.totalSeats}
              </p>
            </div>
          </Card>
          <Card>
            <div className="text-center">
              <p className="text-gray-600 text-sm mb-1">Active Seats</p>
              <p className="text-3xl font-bold text-blue-600">
                {stats.activeSeat}
              </p>
            </div>
          </Card>
          <Card>
            <div className="text-center">
              <p className="text-gray-600 text-sm mb-1">Booked Today</p>
              <p className="text-3xl font-bold text-red-600">
                {stats.bookedSeats}
              </p>
            </div>
          </Card>
          <Card>
            <div className="text-center">
              <p className="text-gray-600 text-sm mb-1">Available Today</p>
              <p className="text-3xl font-bold text-green-600">
                {stats.availableSeats}
              </p>
            </div>
          </Card>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* All Seats */}
          <Card>
            <h2 className="text-xl font-bold text-gray-900 mb-4">All Seats</h2>
            {seatsAsync.isLoading ? (
              <LoadingSpinner />
            ) : (
              <div className="grid grid-cols-6 gap-3">
                {seats.map((seat) => (
                  <button
                    key={seat.id}
                    disabled
                    className={`p-3 rounded-lg border-2 font-semibold text-center ${
                      seat.isActive
                        ? "bg-blue-50 border-blue-300 text-blue-900"
                        : "bg-gray-100 border-gray-300 text-gray-600 opacity-50"
                    }`}
                  >
                    <div className="text-xs font-medium">{seat.seatNumber}</div>
                    {seat.floor && (
                      <div className="text-xs text-gray-600">{seat.floor}</div>
                    )}
                  </button>
                ))}
              </div>
            )}
          </Card>

          {/* Bookings for Date */}
          <Card>
            <h2 className="text-xl font-bold text-gray-900 mb-4">Bookings</h2>
            <div className="mb-4">
              <input
                type="date"
                value={selectedDate}
                onChange={(e) => setSelectedDate(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            {bookingsAsync.isLoading ? (
              <LoadingSpinner />
            ) : bookings.length === 0 ? (
              <p className="text-gray-500 text-center py-8">
                No bookings for this date
              </p>
            ) : (
              <div className="space-y-3">
                {bookings.map((booking) => (
                  <div
                    key={booking.id}
                    className="p-4 bg-gray-50 rounded-lg border border-gray-200"
                  >
                    <div className="flex justify-between items-start">
                      <div>
                        <p className="font-semibold text-gray-900">
                          {booking.seatNumber}
                        </p>
                        <p className="text-sm text-gray-600">
                          {formatDate(booking.bookingDate)}
                        </p>
                      </div>
                      <span className="px-2 py-1 bg-blue-100 text-blue-800 text-xs font-semibold rounded">
                        {booking.bookingType}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </Card>
        </div>
      </main>
    </div>
  );
};
