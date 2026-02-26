import { useState } from "react";
import { Header } from "../components/common/Header";
import { Card } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Alert } from "../components/ui/Alert";
import { LoadingSpinner } from "../components/common/Loading";
import { useAsync } from "../hooks/useAsync";
import { analyticsAPI } from "../api/analytics";
import { formatDate } from "../utils/dateUtils";
import { getErrorMessage } from "../utils/helpers";

export const AnalyticsPage = () => {
  const [fromDate, setFromDate] = useState(() => {
    const date = new Date();
    date.setDate(date.getDate() - 30);
    return date.toISOString().split("T")[0];
  });
  const [toDate, setToDate] = useState(new Date().toISOString().split("T")[0]);
  const [errorMessage, setErrorMessage] = useState("");

  const analyticsAsync = useAsync(
    (from, to) => analyticsAPI.getUtilizationAnalytics(from, to),
    false,
  );

  const handleFetchAnalytics = async () => {
    try {
      await analyticsAsync.execute(fromDate, toDate);
      setErrorMessage("");
    } catch (err) {
      setErrorMessage(getErrorMessage(err));
    }
  };

  const data = analyticsAsync.data?.data;

  return (
    <div className="min-h-screen bg-gray-50">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">Analytics</h1>

        {errorMessage && (
          <Alert
            type="error"
            message={errorMessage}
            onClose={() => setErrorMessage("")}
          />
        )}

        {/* Date Range Filter */}
        <Card className="mb-8">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                From Date
              </label>
              <input
                type="date"
                value={fromDate}
                onChange={(e) => setFromDate(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                To Date
              </label>
              <input
                type="date"
                value={toDate}
                onChange={(e) => setToDate(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <Button
              onClick={handleFetchAnalytics}
              variant="primary"
              isLoading={analyticsAsync.isLoading}
            >
              Generate Report
            </Button>
          </div>
        </Card>

        {analyticsAsync.isLoading ? (
          <LoadingSpinner />
        ) : data ? (
          <div className="space-y-8">
            {/* Summary Stats */}
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <Card>
                <div className="text-center">
                  <p className="text-gray-600 text-sm mb-1">Total Bookings</p>
                  <p className="text-3xl font-bold text-gray-900">
                    {data.totalBookings || 0}
                  </p>
                </div>
              </Card>
              <Card>
                <div className="text-center">
                  <p className="text-gray-600 text-sm mb-1">
                    Average Utilization
                  </p>
                  <p className="text-3xl font-bold text-blue-600">
                    {data.averageUtilizationPercentage?.toFixed(1) || 0}%
                  </p>
                </div>
              </Card>
              <Card>
                <div className="text-center">
                  <p className="text-gray-600 text-sm mb-1">Total Seats</p>
                  <p className="text-3xl font-bold text-green-600">
                    {data.totalSeats || 0}
                  </p>
                </div>
              </Card>
              <Card>
                <div className="text-center">
                  <p className="text-gray-600 text-sm mb-1">Days Analyzed</p>
                  <p className="text-3xl font-bold text-purple-600">
                    {data.daysAnalyzed || 0}
                  </p>
                </div>
              </Card>
            </div>

            {/* Daily Breakdown */}
            {data.dailyUtilization && data.dailyUtilization.length > 0 && (
              <Card>
                <h2 className="text-xl font-bold text-gray-900 mb-4">
                  Daily Utilization
                </h2>
                <div className="overflow-x-auto">
                  <table className="w-full text-sm">
                    <thead className="bg-gray-50">
                      <tr>
                        <th className="px-4 py-2 text-left font-semibold text-gray-700">
                          Date
                        </th>
                        <th className="px-4 py-2 text-right font-semibold text-gray-700">
                          Bookings
                        </th>
                        <th className="px-4 py-2 text-right font-semibold text-gray-700">
                          Utilization %
                        </th>
                      </tr>
                    </thead>
                    <tbody>
                      {data.dailyUtilization.map((day, idx) => (
                        <tr
                          key={idx}
                          className={idx % 2 === 0 ? "bg-white" : "bg-gray-50"}
                        >
                          <td className="px-4 py-3 text-gray-900">
                            {formatDate(day.date)}
                          </td>
                          <td className="px-4 py-3 text-right text-gray-900 font-medium">
                            {day.bookingCount}
                          </td>
                          <td className="px-4 py-3 text-right">
                            <div className="flex items-center justify-end gap-2">
                              <div className="w-24 h-2 bg-gray-200 rounded-full overflow-hidden">
                                <div
                                  className="h-full bg-blue-600 rounded-full transition-all"
                                  style={{
                                    width: `${day.utilizationPercentage}%`,
                                  }}
                                ></div>
                              </div>
                              <span className="font-medium text-gray-900 w-12 text-right">
                                {day.utilizationPercentage?.toFixed(1)}%
                              </span>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </Card>
            )}
          </div>
        ) : (
          <Card className="text-center py-12">
            <p className="text-gray-500 mb-4">
              Select a date range and click "Generate Report" to view analytics
            </p>
          </Card>
        )}
      </main>
    </div>
  );
};
