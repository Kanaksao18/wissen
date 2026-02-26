# Development Guide

## Architecture Overview

### Layer-Based Architecture

The frontend follows a clean, layer-based architecture inspired by industry best practices:

```
┌─────────────────────────────────────────────┐
│         Pages (Container Components)        │
│  (LoginPage, DashboardPage, AdminPage, ...) │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│     Components (Presentation Layer)         │
│  (Button, Input, Card, Header, SeatGrid)   │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│   Hooks & Context (Business Logic)          │
│  (useAuth, useAsync, AuthContext)           │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│    API Services (Data Access Layer)         │
│  (authAPI, bookingsAPI, availabilityAPI)    │
└─────────────────┬───────────────────────────┘
                  │
┌─────────────────▼───────────────────────────┐
│      Backend API (External Service)         │
│     Running on http://localhost:8083/api    │
└─────────────────────────────────────────────┘
```

### Key Design Principles

1. **Separation of Concerns**: Each layer has a specific responsibility
2. **Reusability**: Components and utilities are designed to be reusable
3. **Maintainability**: Clear structure makes the code easy to understand and maintain
4. **Testability**: Isolated functions and components are easier to test
5. **Scalability**: Pattern allows easy addition of new features

## Directory Structure Details

### `/api` - Data Access Layer

Handles all API communication with the backend.

```
api/
├── client.js          # Axios instance with interceptors
├── auth.js           # Authentication endpoints
├── bookings.js       # Booking operations
├── availability.js   # Availability data
├── admin.js          # Admin operations
├── analytics.js      # Analytics data
└── index.js          # Barrel export
```

**Adding a new API**:

```javascript
// /api/newDomain.js
import apiClient from "./client";
import { API_ENDPOINTS } from "../constants/api";

export const newDomainAPI = {
  fetchData: (params) => {
    return apiClient.get(API_ENDPOINTS.GET_NEW_DATA, { params });
  },
};
```

### `/components` - Presentation Layer

Reusable UI and layout components.

```
components/
├── ui/               # Basic UI components
│   ├── Button.jsx
│   ├── Input.jsx
│   ├── Card.jsx
│   ├── Alert.jsx
│   ├── Modal.jsx
│   └── Badge.jsx
├── common/          # Common layout components
│   ├── Header.jsx
│   ├── Loading.jsx
│   ├── EmptyState.jsx
│   └── PrivateRoute.jsx
└── features/        # Feature-specific components
    └── SeatGrid.jsx
```

**Component Pattern**:

```javascript
// Button.jsx
export const Button = ({
  children,
  variant = "primary",
  size = "md",
  isLoading = false,
  disabled = false,
  className = "",
  ...props
}) => {
  // Component logic
};
```

### `/hooks` - Logic Layer

Custom React hooks for shared logic.

```
hooks/
├── useAuth.js       # Authentication hook
├── useAsync.js      # Async operations hook
└── index.js         # Barrel export
```

**Hook Pattern**:

```javascript
// useAsync.js
export const useAsync = (asyncFunction, immediate = true) => {
  const [status, setStatus] = useState("idle");
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);

  const execute = useCallback(
    async (...args) => {
      // Implementation
    },
    [asyncFunction],
  );

  return { execute, status, data, error, isLoading, isError, isSuccess };
};

// Usage in component
const { execute, isLoading, data } = useAsync(apiFunction);
await execute(args);
```

### `/pages` - Container Components

Page-level components that compose features.

```
pages/
├── LoginPage.jsx      # Authentication page
├── DashboardPage.jsx  # User dashboard
├── AdminPage.jsx      # Admin panel
├── AnalyticsPage.jsx  # Analytics dashboard
└── index.js           # Barrel export
```

**Page Pattern**:

```javascript
export const DashboardPage = () => {
  const { user } = useAuth();
  const { execute, isLoading, data } = useAsync(apiFunction);

  useEffect(() => {
    execute();
  }, []);

  return (
    <div>
      <Header />
      {/* Page content */}
    </div>
  );
};
```

### `/utils` - Utility Functions

Pure functions for date handling, validation, etc.

```
utils/
├── dateUtils.js      # Date formatting and manipulation
├── helpers.js        # General helpers
├── validation.js     # Form validation
└── index.js          # Barrel export
```

### `/contexts` - State Management

React Context for global state.

```
contexts/
└── AuthContext.jsx   # Authentication context
```

## Common Patterns

### 1. API Call Pattern

```javascript
// In component
const { execute, isLoading, data, error } = useAsync(
  () => availabilityAPI.getDailyAvailability(date),
  false,
);

useEffect(() => {
  execute(date);
}, [date]);

if (isLoading) return <LoadingSpinner />;
if (error) return <Alert type="error" message={error.message} />;
return <div>{/* Display data */}</div>;
```

### 2. Form Handling Pattern

```javascript
const [formData, setFormData] = useState({ email: "", password: "" });
const [errors, setErrors] = useState({});

const handleSubmit = (e) => {
  e.preventDefault();

  // Validate
  const newErrors = validateForm(formData, {
    email: { required: true, type: "email" },
    password: { required: true, minLength: 6 },
  });

  if (!isFormValid(newErrors)) {
    setErrors(newErrors);
    return;
  }

  // Submit
  handleLogin();
};
```

### 3. Component Composition Pattern

```javascript
// Compose components into higher-level components
export const BookingCard = ({ booking }) => (
  <Card>
    <div className="flex justify-between items-start">
      <div>
        <p className="font-semibold">{booking.seatNumber}</p>
        <p className="text-sm text-gray-600">{formatDate(booking.date)}</p>
      </div>
      <Badge variant="blue">{booking.type}</Badge>
    </div>
  </Card>
);

// Use in page
export const DashboardPage = () => {
  const bookings = [];
  return (
    <div className="space-y-3">
      {bookings.map((booking) => (
        <BookingCard key={booking.id} booking={booking} />
      ))}
    </div>
  );
};
```

## Adding New Features

### Example: Add a "Release Booking" Feature

#### Step 1: Add API

```javascript
// /api/bookings.js
export const bookingsAPI = {
  // ... existing methods
  releaseBooking: (bookingId) => {
    return apiClient.delete(API_ENDPOINTS.RELEASE_SEAT, {
      data: { bookingId },
    });
  },
};
```

#### Step 2: Add to Your Page

```javascript
// /pages/DashboardPage.jsx
const handleReleaseBooking = async (bookingId) => {
  try {
    await bookingsAPI.releaseBooking(bookingId);
    setSuccessMessage("Booking released successfully!");
    // Refresh data
  } catch (err) {
    setErrorMessage(getErrorMessage(err));
  }
};
```

#### Step 3: Add UI

```javascript
<BookingCard booking={booking} onRelease={handleReleaseBooking} />
```

### Example: Add a New Page

#### Step 1: Create Page Component

```javascript
// /pages/BookingHistoryPage.jsx
import { useAsync } from "../hooks/useAsync";
import { bookingsAPI } from "../api/bookings";

export const BookingHistoryPage = () => {
  const { execute, isLoading, data } = useAsync(
    () => bookingsAPI.getMyBookings(),
    true,
  );

  return (
    <div>
      <Header />
      {/* Page content */}
    </div>
  );
};
```

#### Step 2: Add Route

```javascript
// /App.jsx
<Route
  path="/history"
  element={
    <PrivateRoute>
      <BookingHistoryPage />
    </PrivateRoute>
  }
/>
```

#### Step 3: Add Navigation Link

```javascript
// /components/common/Header.jsx
<Link to="/history" className="text-gray-600 hover:text-gray-900">
  History
</Link>
```

## Best Practices

### Performance

- Use `useCallback` for expensive computations
- Implement code splitting for routes
- Lazy load components if needed
- Memoize components with `React.memo` if needed

### Code Quality

- Keep components small and focused
- Use descriptive variable and function names
- Add comments for complex logic
- Follow consistent code style

### Error Handling

- Wrap API calls in try-catch
- Show user-friendly error messages
- Log errors for debugging
- Implement proper error boundaries

### Security

- Never store sensitive data in localStorage (only for JWT)
- Sanitize user input
- Use environment variables for URLs
- Implement CSRF protection if needed

### Testing

- Write unit tests for utilities
- Test components with React Testing Library
- Test API calls with MSW (Mock Service Worker)
- Test hooks independently

## Debugging Tips

### 1. API Issues

- Open DevTools → Network tab
- Check request/response headers and body
- Verify token is being sent
- Check CORS headers

### 2. State Issues

- Use React DevTools to inspect component state
- Check AuthContext state
- Log state changes

### 3. Routing Issues

- Check route paths match navigation links
- Verify PrivateRoute is wrapping protected routes
- Check redirect logic

### 4. Styling Issues

- Inspect element with DevTools
- Check Tailwind CSS specificity
- Verify classes are spelled correctly

## Performance Optimization

### Code Splitting

```javascript
const DashboardPage = React.lazy(() => import("./pages/DashboardPage"));

<Suspense fallback={<LoadingSpinner />}>
  <DashboardPage />
</Suspense>;
```

### Memoization

```javascript
export const BookingCard = React.memo(({ booking, onRelease }) => (
  <Card>{/* Component content */}</Card>
));
```

### Optimization Hooks

```javascript
const queryParams = useMemo(
  () => ({
    fromDate,
    toDate,
  }),
  [fromDate, toDate],
);
```

## Troubleshooting Common Issues

### "useAuth must be used within AuthProvider"

- Ensure `<AuthProvider>` wraps `<App>`
- Check component is inside AuthProvider

### Token not being sent to API

- Check localStorage has 'authToken'
- Verify axios interceptor is working
- Check Authorization header in Network tab

### Pages not rendering

- Check route path matches navigation link
- Verify PrivateRoute allows access
- Check page component exists and exports

## Resources

- [React Documentation](https://react.dev)
- [Vite Guide](https://vitejs.dev)
- [Tailwind CSS](https://tailwindcss.com)
- [React Router](https://reactrouter.com)
- [Axios Documentation](https://axios-http.com)

---

Happy coding! 🚀
