# IAM Frontend

Next.js frontend for the Identity and Access Management system.

## Features

- 🔐 JWT Authentication
- 🎨 Modern UI with Tailwind CSS
- 📱 Responsive Design
- 🔒 Protected Routes
- 🎯 Role-Based Access Control
- ⚡ Fast Refresh with Next.js

## Tech Stack

- Next.js 14 (App Router)
- TypeScript
- Tailwind CSS
- Zustand (State Management)
- React Hook Form
- Axios

## Getting Started

1. Install dependencies:
```bash
npm install
```

2. Create `.env.local` file:
```bash
cp .env.example .env.local
```

3. Start the development server:
```bash
npm run dev
```

4. Open [http://localhost:3000](http://localhost:3000)

## Project Structure

```
frontend/
├── src/
│   ├── app/              # Next.js App Router pages
│   │   ├── login/        # Login page
│   │   ├── signup/       # Signup page
│   │   ├── dashboard/    # Dashboard page
│   │   └── page.tsx      # Home page
│   ├── services/         # API services
│   │   ├── authService.ts
│   │   └── testService.ts
│   └── store/            # Zustand stores
│       └── authStore.ts  # Authentication state
├── public/               # Static files
└── package.json
```

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm start` - Start production server
- `npm run lint` - Run ESLint

## Environment Variables

Create a `.env.local` file with:

```
NEXT_PUBLIC_API_URL=http://localhost:8080/api
```

## Authentication Flow

1. User signs up at `/signup`
2. User logs in at `/login`
3. JWT token is stored in localStorage
4. Protected routes check authentication
5. Token is sent with API requests

## Role-Based Content

- **USER**: Access to user board
- **MODERATOR**: Access to user + moderator boards
- **ADMIN**: Access to all boards

