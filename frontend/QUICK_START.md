# Quick Start Guide

## 5-Minute Setup

### 1. Install Dependencies

```bash
cd frontend
npm install
```

### 2. Configure Backend URL

Create `.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8083/api
```

### 3. Start Development Server

```bash
npm run dev
```

Open browser: **http://localhost:5173**

## Default Login Credentials

```
Email: user@example.com
Password: password123
```

## What You Can Do

### As a Regular User

- ✅ Login to the system
- ✅ View available seats by date
- ✅ Book seats interactively
- ✅ Manage your bookings
- ✅ Check booking history

### As an Admin

- ✅ Everything users can do, plus:
- ✅ View admin dashboard
- ✅ See all seats and their status
- ✅ View all bookings for any date
- ✅ Access analytics and reports
- ✅ Generate utilization reports
- ✅ View daily utilization trends

## Project Structure

```
frontend/
├── src/
│   ├── api/              # API calls
│   ├── components/       # UI and feature components
│   ├── contexts/         # Auth state
│   ├── hooks/            # Custom hooks
│   ├── pages/            # Page components
│   ├── utils/            # Utilities
│   ├── constants/        # Constants
│   ├── App.jsx           # Router
│   └── main.jsx          # Entry point
├── index.html            # HTML template
├── vite.config.js        # Vite config
├── package.json          # Dependencies
└── README.md             # Full documentation
```

## Common Commands

```bash
# Start development
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

## Browser DevTools Tips

### Check Authentication

1. Open DevTools (F12)
2. Go to Application → Local Storage
3. Look for keys: `authToken`, `user`

### Monitor API Calls

1. Go to Network tab
2. Check requests to `/api/`
3. Verify Authorization header with Bearer token

### Debug Components

1. Install React DevTools extension
2. Inspect components and their state
3. Check props being passed

## API Endpoints Used

### Authentication

- `POST /auth/login` - Login

### Bookings

- `POST /bookings` - Book a seat
- `GET /bookings/my` - Your bookings
- `DELETE /bookings/release` - Release booking

### Availability

- `GET /availability/daily?date=2026-02-26` - Daily seats
- `GET /availability/weekly?startDate=2026-02-26` - Weekly seats

### Admin Only

- `GET /admin/seats` - All seats
- `GET /admin/bookings?date=2026-02-26` - Daily bookings
- `GET /analytics/utilization?fromDate=2026-01-26&toDate=2026-02-26` - Reports

## Troubleshooting

### Port Already in Use

```bash
# Kill process on port 5173
# Windows
netstat -ano | findstr :5173
taskkill /PID [PID] /F

# Mac/Linux
lsof -ti:5173 | xargs kill -9
```

### Module Not Found

```bash
# Reinstall dependencies
rm -rf node_modules
npm install
```

### API Connection Error

- Check backend is running on port 8083
- Verify `.env.local` has correct `VITE_API_BASE_URL`
- Check browser console for CORS errors

### Build Fails

```bash
npm run build -- --force
```

## Next Steps

1. **Explore the UI** - Navigate through all pages
2. **Test Bookings** - Try booking and releasing seats
3. **Check Admin Features** - (if you're an admin user)
4. **Review Code** - Check `/src` folder structure
5. **Read Docs** - See [README.md](./README.md) and [DEVELOPMENT.md](./DEVELOPMENT.md)

## File Structure Quick Reference

```
src/
├── api/               # Backend integration
│   └── bookings.js   # Booking operations
├── pages/            # Full pages
│   └── DashboardPage.jsx
├── components/       # Reusable components
│   ├── ui/          # Buttons, cards, inputs
│   └── common/      # Header, loading, routes
├── hooks/            # useAuth, useAsync
├── contexts/         # AuthContext
└── utils/            # Helpers, date utils
```

## Performance Tips

- App loads components on demand
- Token automatically injected in API calls
- Responsive design works on mobile
- Optimized build for production

## Need Help?

1. Check [README.md](./README.md) for documentation
2. See [DEVELOPMENT.md](./DEVELOPMENT.md) for architecture
3. Check browser console for errors
4. Review Network tab for API issues
5. Look at component props/state in React DevTools

## What's Next?

After getting familiar with the app:

1. **Customize Styling** - Adjust Tailwind classes in components
2. **Add Features** - Follow patterns in existing pages
3. **Deploy** - See [DEPLOYMENT.md](./DEPLOYMENT.md)
4. **Test** - Add tests for your changes
5. **Monitor** - Add analytics/error tracking

---

**Happy coding! 🚀**

For detailed information, see the [full README](./README.md)
