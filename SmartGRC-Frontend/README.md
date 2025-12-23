# SmartGRC Frontend

A modern React.js frontend application for the SmartGRC (Governance, Risk & Compliance) system.

## Features

- 🎨 Professional dashboard matching Eramba-style design
- 🔐 JWT-based authentication
- 📊 Risk heatmap visualization
- ✅ Task management (Expired, Today, Future)
- 🎯 Role-based navigation
- 📱 Responsive design with Tailwind CSS

## Tech Stack

- **React 18** - UI library
- **Vite** - Build tool and dev server
- **React Router** - Routing
- **Axios** - HTTP client
- **Tailwind CSS** - Styling
- **Lucide React** - Icons
- **date-fns** - Date utilities

## Prerequisites

- Node.js 18+ and npm/yarn
- SmartGRC Backend running on `http://localhost:8080`

## Installation

1. Navigate to the frontend directory:
```bash
cd SmartGRC-Frontend
```

2. Install dependencies:
```bash
npm install
```

## Development

Start the development server:

```bash
npm run dev
```

The application will be available at `http://localhost:3000`

## Building for Production

```bash
npm run build
```

The built files will be in the `dist` directory.

## Configuration

The API base URL is configured in `src/services/api.js`. By default, it points to `http://localhost:8080/api`.

To change it, either:
1. Modify the `API_BASE_URL` in `src/services/api.js`
2. Or set the environment variable `VITE_API_URL` in a `.env` file

## Project Structure

```
src/
├── components/          # Reusable components
│   ├── dashboard/      # Dashboard-specific components
│   ├── Header.jsx      # Top navigation bar
│   ├── Sidebar.jsx     # Left navigation menu
│   └── Layout.jsx      # Main layout wrapper
├── contexts/           # React contexts
│   └── AuthContext.jsx # Authentication state
├── pages/              # Page components
│   ├── Dashboard.jsx   # Main dashboard
│   ├── Login.jsx       # Login page
│   └── ...             # Other pages
├── services/           # API services
│   └── api.js         # API client and endpoints
├── App.jsx            # Main app component
└── main.jsx           # Entry point
```

## API Integration

The frontend connects to the following backend endpoints:

- `/api/auth/login` - User authentication
- `/api/auth/me` - Get current user
- `/api/dashboard/*` - Dashboard data
- `/api/risks/*` - Risk management
- `/api/policies/*` - Policy management
- `/api/audits/*` - Audit management
- `/api/incidents/*` - Incident management
- `/api/programs/*` - Program management
- `/api/controls/*` - Control management

## Default Credentials

- Username: `admin`
- Password: `admin` (or as configured in your backend)

## Features Implemented

✅ Authentication & Authorization
✅ Dashboard with Risk Heatmap
✅ Task Management Columns
✅ Navigation Sidebar
✅ Responsive Header
✅ API Integration Layer

## Coming Soon

- Full CRUD for all modules
- Advanced filtering and search
- Export functionality
- Real-time notifications
- Advanced charts and visualizations

## License

This project is part of the SmartGRC system.

