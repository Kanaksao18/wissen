# SeatBooking Frontend

## Features

- User authentication with JWT
- Seat booking system
- Availability views (daily and weekly)
- Admin dashboard with analytics
- Utilization reports
- Responsive design with Tailwind CSS

## Tech Stack

- React 19
- Vite
- Tailwind CSS 4
- React Router 6
- Axios

## Getting Started

### Prerequisites

- Node.js 18+
- npm or yarn

### Installation

1. Install dependencies:

```bash
npm install
```

2. Create a `.env.local` file:

```bash
VITE_API_BASE_URL=http://localhost:8083/api
```

3. Start the development server:

```bash
npm run dev
```

The application will be available at `http://localhost:5173`

### Build for Production

```bash
npm run build
```

### Preview Production Build

```bash
npm run preview
```

## Project Structure

```
src/
├── api/                    # API client and service layer
│   ├── client.js          # Axios client configuration
│   ├── auth.js            # Auth API calls
│   ├── bookings.js        # Bookings API calls
│   ├── availability.js    # Availability API calls
│   ├── admin.js           # Admin API calls
│   └── analytics.js       # Analytics API calls
├── components/            # React components
│   ├── common/           # Common components
│   │   ├── Header.jsx
│   │   ├── Loading.jsx
│   │   ├── PrivateRoute.jsx
│   │   └── EmptyState.jsx
│   └── ui/               # UI components
│       ├── Button.jsx
│       ├── Input.jsx
│       ├── Card.jsx
│       └── Alert.jsx
├── contexts/              # React contexts
│   └── AuthContext.jsx   # Authentication context
├── hooks/                 # Custom hooks
│   ├── useAuth.js        # Auth hook
│   └── useAsync.js       # Async hook
├── pages/                 # Page components
│   ├── LoginPage.jsx
│   ├── DashboardPage.jsx
│   ├── AdminPage.jsx
│   └── AnalyticsPage.jsx
├── utils/                 # Utility functions
│   ├── dateUtils.js      # Date formatting utilities
│   └── helpers.js        # General helper functions
├── constants/             # Constants
│   └── api.js            # API constants
├── App.jsx               # Main App component
├── main.jsx              # Entry point
└── index.css             # Global styles

```

## Key Features

### Authentication

- Email/password login
- JWT token management
- Automatic token refresh on API errors
- Protected routes based on user role

### Booking System

- View available seats by date
- Book seats with date selection
- View personal bookings
- Release booked seats

### Admin Dashboard

- View all seats and their status
- See bookings for specific dates
- Monitor seat utilization
- Generate analytics reports

### Analytics

- Utilization percentage tracking
- Date-range reporting
- Daily breakdown statistics
- Visual utilization charts

## API Integration

All API calls are centralized in the `/src/api/` folder with proper error handling and token management.

### Authentication

- `POST /auth/login` - User login

### Bookings

- `POST /bookings` - Book a seat
- `DELETE /bookings/release` - Release a booking
- `GET /bookings/my` - Get user's bookings

### Availability

- `GET /availability/daily?date=YYYY-MM-DD` - Daily availability
- `GET /availability/weekly?startDate=YYYY-MM-DD` - Weekly availability

### Admin

- `GET /admin/seats` - All seats
- `GET /admin/bookings?date=YYYY-MM-DD` - Bookings for date
- `GET /admin/availability/weekly?startDate=YYYY-MM-DD` - Weekly availability

### Analytics

- `GET /analytics/utilization?fromDate=YYYY-MM-DD&toDate=YYYY-MM-DD` - Utilization analysis

## Development

### Code Structure

- Follows component-driven architecture
- Separates concerns (API, UI, logic)
- Reusable components and hooks
- Clean, readable code

### Styling

- Tailwind CSS for styling
- Consistent color scheme
- Responsive design patterns
- Custom animations

## Environment Variables

Create a `.env.local` file in the root:

```
VITE_API_BASE_URL=http://localhost:8083/api
```

## License

Proprietary - All rights reserved
