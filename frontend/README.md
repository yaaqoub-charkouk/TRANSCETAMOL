# Transcetamol Frontend

The web application for **Transcetamol** — an AI-powered healthcare platform that connects patients with verified doctors, simplifies appointment booking, and provides AI health insights.

---

## Tech Stack

- **Framework**: [React 19](https://react.dev/) + [React Router v8](https://reactrouter.com/)
- **Build Tool**: [Vite](https://vite.dev/)
- **Language**: [TypeScript](https://www.typescriptlang.org/)
- **Styling**: [Tailwind CSS v4](https://tailwindcss.com/)
- **Icons**: [Lucide React](https://lucide.dev/) & [@icons-pack/react-simple-icons](https://github.com/icons-pack/react-simple-icons)
- **Containerization**: [Docker](https://www.docker.com/) (Node 22 Alpine + pnpm)

---

## Getting Started

### Prerequisites

- [Node.js](https://nodejs.org/) (v22+ recommended)
- [pnpm](https://pnpm.io/) (v11+)

### Local Development

1. Navigate to the frontend directory:
   ```bash
   cd frontend/Transcetamol
   ```

2. Install dependencies:
   ```bash
   pnpm install
   ```

3. Start the development server:
   ```bash
   pnpm dev
   ```
   Open your browser at `http://localhost:5173`.

4. Build for production:
   ```bash
   pnpm build
   ```

5. Preview production build locally:
   ```bash
   pnpm preview
   ```

---

## Docker Setup

The project includes a multi-stage Docker container built with Node 22 Alpine and `pnpm`.

### 1. Build the Docker Image

Run from the `frontend` folder:

```bash
docker build -t transcetamol-frontend -f Dockerfile Transcetamol
```

*(Or if running from the root project directory)*:
```bash
docker build -t transcetamol-frontend -f frontend/Dockerfile frontend/Transcetamol
```

### 2. Run the Docker Container

```bash
docker run -d -p 4173:4173 --name transcetamol-app transcetamol-frontend
```

Access the containerized app in your browser at `http://localhost:4173`.

### 3. Stop or Manage Container

```bash
# View running containers
docker ps

# Stop container
docker stop transcetamol-app

# Remove container
docker rm transcetamol-app
```

---

## Project Structure

```text
frontend/
├── Dockerfile                  # Production Docker container setup
└── Transcetamol/
    ├── public/                 # Static assets (favicons, public SVGs)
    ├── src/
    │   ├── assets/             # Brand SVGs and images
    │   ├── components/
    │   │   ├── homepage/       # Homepage sections (Hero, Doctors, Features, etc.)
    │   │   ├── navigation/     # PublicNavbar, Footer
    │   │   └── ui/             # Reusable cards and button components
    │   ├── pages/              # Route pages (Home, etc.)
    │   ├── types/              # TypeScript type definitions
    │   ├── utils/              # Helper utilities (ScrollToHash)
    │   ├── App.tsx             # Root router outlet & scroll handlers
    │   ├── main.tsx            # React application entrypoint
    │   └── index.css           # Global Tailwind CSS v4 design tokens
    ├── package.json
    ├── pnpm-lock.yaml
    └── vite.config.ts
```
