import { useState, useEffect } from "react";
import { Header } from "../components/common/Header";
import { Card } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Alert } from "../components/ui/Alert";
import { LoadingSpinner } from "../components/common/Loading";
import { useAsync } from "../hooks/useAsync";
import { availabilityAPI } from "../api/availability";
import { bookingsAPI } from "../api/bookings";
import { formatDate } from "../utils/dateUtils";
import { getErrorMessage } from "../utils/helpers";

export const DashboardPage = () => {
  const [selectedDate, setSelectedDate] = useState(
    new Date().toISOString().split("T")[0],
  );
  const [selectedSeatId, setSelectedSeatId] = useState(null);
  const [successMessage, setSuccessMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");

  const availabilityAsync = useAsync(
    (date) => availabilityAPI.getDailyAvailability(date),
    false,
  );
  const myBookingsAsync = useAsync(() => bookingsAPI.getMyBookings(), false);
  const bookSeatAsync = useAsync(
    (seatId, date) => bookingsAPI.bookSeat(seatId, date),
    false,
  );

  // Load data on mount and when date changes
  useEffect(() => {
    availabilityAsync.execute(selectedDate);
    myBookingsAsync.execute();
  }, [selectedDate]);

  const handleBookSeat = async () => {
    if (!selectedSeatId) return;

    try {
      await bookSeatAsync.execute(selectedSeatId, selectedDate);
      setSuccessMessage("Seat booked successfully!");
      setSelectedSeatId(null);
      // Refresh data
      availabilityAsync.execute(selectedDate);
      myBookingsAsync.execute();
      setTimeout(() => setSuccessMessage(""), 3000);
    } catch (err) {
      setErrorMessage(getErrorMessage(err));
    }
  };

  const availability = availabilityAsync.data?.data;
  const myBookings = myBookingsAsync.data?.data || [];

  const isToday =
    new Date(selectedDate).toDateString() === new Date().toDateString();

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {successMessage && (
          <Alert
            type="success"
            message={successMessage}
            onClose={() => setSuccessMessage("")}
          />
        )}
        {errorMessage && (
          <Alert
            type="error"
            message={errorMessage}
            onClose={() => setErrorMessage("")}
          />
        )}

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left: Seat Selection */}
          <div className="lg:col-span-2">
            <Card>
              <div className="mb-6">
                <h2 className="text-2xl font-bold text-gray-900 mb-4">
                  Book a Seat
                </h2>

                <div className="mb-6">
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Select Date
                  </label>
                  <input
                    type="date"
                    value={selectedDate}
                    onChange={(e) => setSelectedDate(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>

                {availabilityAsync.isLoading ? (
                  <LoadingSpinner />
                ) : (
                  <>
                    <div className="mb-4">
                      <div className="flex items-center justify-between mb-4">
                        <div>
                          <p className="text-sm text-gray-600">
                            {availability?.availableCount} available /{" "}
                            {availability?.totalSeats} total seats
                          </p>
                        </div>
                        <div className="flex gap-2 text-xs">
                          <span className="flex items-center gap-1">
                            <span className="w-3 h-3 bg-green-500 rounded"></span>{" "}
                            Available
                          </span>
                          <span className="flex items-center gap-1">
                            <span className="w-3 h-3 bg-red-500 rounded"></span>{" "}
                            Booked
                          </span>
                        </div>
                      </div>
                    </div>

                    <div className="grid grid-cols-6 gap-3 mb-6">
                      {availability?.availableSeats?.map((seat) => (
                        <button
                          key={seat.id}
                          onClick={() => setSelectedSeatId(seat.id)}
                          className={`p-3 rounded-lg border-2 transition-all font-semibold ${
                            selectedSeatId === seat.id
                              ? "bg-blue-600 border-blue-600 text-white"
                              : "bg-green-50 border-green-300 text-green-900 hover:border-green-500"
                          }`}
                        >
                          {seat.seatNumber}
                        </button>
                      ))}
                    </div>

                    <div className="grid grid-cols-6 gap-3 mb-6">
                      {availability?.bookings?.map((booking) => (
                        <button
                          key={booking.id}
                          disabled
                          className="p-3 rounded-lg border-2 border-red-300 bg-red-50 text-red-900 font-semibold cursor-not-allowed opacity-60"
                        >
                          {booking.seatNumber}
                        </button>
                      ))}
                    </div>
                  </>
                )}

                {selectedSeatId && (
                  <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-4">
                    <p className="text-sm text-blue-900 mb-4">
                      You've selected seat{" "}
                      {
                        availability?.availableSeats?.find(
                          (s) => s.id === selectedSeatId,
                        )?.seatNumber
                      }{" "}
                      for {formatDate(selectedDate)}
                    </p>
                    <Button
                      onClick={handleBookSeat}
                      isLoading={bookSeatAsync.isLoading}
                      variant="primary"
                      className="w-full"
                    >
                      Confirm Booking
                    </Button>
                  </div>
                )}
              </div>
            </Card>
          </div>

          {/* Right: My Bookings */}
          <div>
            <Card>
              <h3 className="text-xl font-bold text-gray-900 mb-4">
                My Bookings
              </h3>

              {myBookingsAsync.isLoading ? (
                <LoadingSpinner />
              ) : myBookings.length === 0 ? (
                <p className="text-gray-500 text-center py-8">
                  No bookings yet
                </p>
              ) : (
                <div className="space-y-3">
                  {myBookings.map((booking) => (
                    <div
                      key={booking.id}
                      className="p-4 bg-gray-50 rounded-lg border border-gray-200"
                    >
                      <div className="flex justify-between items-start mb-2">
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
        </div>
      </main>
    </div>
  );
};
