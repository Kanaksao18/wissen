export const formatDate = (date) => {
  if (!date) return "";
  return new Date(date).toLocaleDateString("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
};

export const formatDateTime = (dateTime) => {
  if (!dateTime) return "";
  return new Date(dateTime).toLocaleDateString("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
};

export const getWeekDates = (startDate) => {
  const date = new Date(startDate);
  const dates = [];

  for (let i = 0; i < 7; i++) {
    const currentDate = new Date(date);
    currentDate.setDate(currentDate.getDate() + i);
    dates.push(currentDate.toISOString().split("T")[0]);
  }

  return dates;
};

export const isToday = (date) => {
  const today = new Date();
  const compareDate = new Date(date);
  return (
    today.getFullYear() === compareDate.getFullYear() &&
    today.getMonth() === compareDate.getMonth() &&
    today.getDate() === compareDate.getDate()
  );
};

export const isFutureDate = (date) => {
  return new Date(date) > new Date();
};

export const formatTime = (hour) => {
  const h = Math.floor(hour);
  const m = (hour % 1) * 60;
  return `${h.toString().padStart(2, "0")}:${m.toString().padStart(2, "0")}`;
};
