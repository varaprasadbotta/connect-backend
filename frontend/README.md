# Connect Web

React and TypeScript frontend for the Connect REST API. Use Node.js 22.12 or newer and start the backend before running Vite.

```bash
npm ci
cp .env.example .env
npm run dev
```

Vite serves the app at http://127.0.0.1:5173. The development and preview servers proxy `/api/v1` to `VITE_API_PROXY_TARGET`, which defaults to the backend on port 8080. The browser uses `VITE_API_BASE_URL`, which defaults to the same-origin `/api/v1` path. For a production deployment, proxy that path to the API and configure the static server to return `index.html` for frontend routes.

`npm run build` type-checks and builds the production bundle into `dist/`.

## Project structure

| Folder | Purpose |
| --- | --- |
| `src/app` | React Router routes and session provider |
| `src/api` | Single endpoint registry and configured Axios client |
| `src/services` | Typed HTTP operations grouped by API module |
| `src/hooks` | One hook per API operation, built on shared state, effects, and request cancellation |
| `src/features` | Containers and presenters for authentication, feeds, posts, search, profiles, and notifications |
| `src/components` | Shared presentation components and shadcn/ui primitives |
| `src/types` | Request and response types from the API contract |

Lists use the backend's page and size parameters. Sessions are stored per browser tab. Reaction buttons reflect changes made on the current screen. The post menu provides explicit removal actions for likes, reposts, and bookmarks created elsewhere.
