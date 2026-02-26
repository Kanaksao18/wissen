# SeatBooking Frontend

A professional React + Vite + Tailwind CSS application for managing seat bookings with an intuitive user interface and admin dashboard.

## Overview

SeatBooking is a modern web application that allows employees to:

- Book office seats for specific dates
- View seat availability (daily and weekly)
- Manage their bookings
- View utilization analytics (admin only)

Administrators can:

- Monitor all seat bookings and availability
- Generate usage reports
- Analyze seat utilization trends

## Live Features

### User Dashboard

- **Seat Booking**: Interactive seat selection with real-time availability updates
- **Booking Management**: View and manage personal bookings
- **Date Navigation**: Easy date picking for future bookings
- **Responsive Design**: Works seamlessly on desktop and mobile

### Admin Panel

- **Seat Management**: View all seats with status indicators
- **Booking Overview**: See all bookings for selected dates
- **Zone Organization**: Seats organized by floor/zone for easy identification

### Analytics

- **Utilization Reports**: Track seat usage over time periods
- **Daily Breakdown**: Visualize daily usage patterns
- **Trend Analysis**: Identify peak booking times

## Tech Stack

- **Framework**: React 19
- **Build Tool**: Vite
- **Styling**: Tailwind CSS 4
- **Routing**: React Router 6
- **HTTP Client**: Axios
- **State Management**: React Context + Hooks

## Getting Started

### Prerequisites

- Node.js 18 or higher
- npm or yarn

### Installation

1. **Navigate to frontend directory**

```bash
cd frontend
```

2. **Install dependencies**

```bash
npm install
```

3. **Configure environment**
   Create `.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8083/api
```

4. **Start development server**

```bash
npm run dev
```

Visit `http://localhost:5173` in your browser.

### Production Build

```bash
# Build
npm run build

# Preview build
npm run preview
```

## Project Structure

```
frontend/
├── src/
│   ├── api/                    # API client and services
│   │   ├── client.js          # Axios configuration
│   │   ├── auth.js            # Authentication endpoints
│   │   ├── bookings.js        # Booking operations
│   │   ├── availability.js    # Availability endpoints
│   │   ├── admin.js           # Admin operations
│   │   └── analytics.js       # Analytics data
│   ├── components/
│   │   ├── common/            # Shared components
│   │   ├── ui/                # UI primitives
│   │   └── features/          # Feature-specific components
│   ├── contexts/              # React Context (Auth)
│   ├── hooks/                 # Custom hooks
│   ├── pages/                 # Page components
│   ├── utils/                 # Utilities
│   ├── constants/             # App constants
│   ├── App.jsx                # Root component
│   ├── main.jsx               # Entry point
│   └── index.css              # Global styles
└── package.json
```

## Key Features

### Authentication

- Email/password login
- JWT token management
- Protected routes with role-based access

### Booking System

- Interactive seat grid
- Date-based availability
- Personal booking history
- Real-time updates

### Admin Dashboard

- Complete seat overview
- Booking management
- Usage statistics

### Analytics

- Utilization tracking
- Date-range reporting
- Visual charts

## API Integration

All API calls are abstracted through service layer:

```javascript
// Authentication
authAPI.login(email, password);

// Bookings
bookingsAPI.bookSeat(seatId, bookingDate);
bookingsAPI.releaseSeat(bookingId);
bookingsAPI.getMyBookings(fromDate, toDate);

// Availability
availabilityAPI.getDailyAvailability(date);
availabilityAPI.getWeeklyAvailability(startDate);

// Admin
adminAPI.getAllSeats();
adminAPI.getBookingsForDate(date);

// Analytics
analyticsAPI.getUtilizationAnalytics(fromDate, toDate);
```

## Components

### UI Components

- **Button** - Versatile button with variants and states
- **Input** - Form input with validation
- **Card** - Container with styling
- **Alert** - Message display
- **Modal** - Dialog component
- **Badge** - Status indicators

### Common Components

- **Header** - Navigation bar
- **PrivateRoute** - Route protection
- **LoadingSpinner** - Loading indicator
- **EmptyState** - Empty state display

## Development

### Adding API Endpoint

1. Create in `/src/api/[domain].js`
2. Add constant to `/src/constants/api.js`
3. Use with `useAsync` hook

### Creating Page

1. Create in `/src/pages/`
2. Add route to `App.jsx`
3. Wrap with `<PrivateRoute>` if needed

### Adding Component

1. Create in `/src/components/ui/` or `/src/components/common/`
2. Export from `/src/components/index.js`

## Styling

- **Framework**: Tailwind CSS 4
- **Approach**: Mobile-first responsive design
- **Colors**: Blue primary, Green success, Red error, Yellow warning
- **Animations**: Custom fadeIn and slideIn

## Troubleshooting

### API Connection Issues

- Check `VITE_API_BASE_URL` configuration
- Ensure backend is running
- Check browser console for errors

### Authentication

- Verify login credentials
- Check localStorage for token
- Browser DevTools → Application tab

### Build Issues

```bash
rm -rf node_modules && npm install
rm -rf .vite
```

## Environment Variables

```env
VITE_API_BASE_URL=http://localhost:8083/api
```

## License

Proprietary - All rights reserved

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.
