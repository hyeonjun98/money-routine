# Frontend Project Architecture & Conventions

## 1. Base Setup

- **Framework**: Next.js (App Router)
- **Styling**: TailwindCSS
- **State Management**: Zustand, React Query
- **HTTP Client**: Axios
- **Testing Tools**: Storybook, Mock Service Worker (MSW handlers are organized by domain)
- **Animation**: Motion

---

## 2. Environment Variables & Configuration

- Use `.env` files for environment configuration.
- Server URLs, API keys, and other sensitive configuration values must be stored in environment variables.
- Public variables exposed to the client must use the `NEXT_PUBLIC_` prefix.
- Separate environments when needed:
    - `.env.local`
    - `.env.development`
    - `.env.production`

---

## 3. Folder Structure

This project follows the Next.js App Router architecture.

### Routing Structure
- Each route folder may contain its own `components/` directory.
- Components used only within a specific page should live inside that page's route folder.
- All visually testable components must have a corresponding Storybook story.
- API mocking is handled via MSW, with the ability to switch between mock and real APIs per endpoint.

### Core Directories

- `store/`  
  Zustand stores, organized by domain.

- `api/`  
  Domain-based API functions located in `api/endpoints/*`.

- `types/`  
  Request/response types.  
  Domain-based types located in `types/endpoints/*`.

- `common/`  
  Shared UI components.

- `hooks/`  
  Custom React hooks.

- `lib/`  
  Pure utility functions without state.

- `utils/`  
  Project-wide reusable tools (e.g., `formatDate.js`).

- `assets/`  
  Static assets such as logos and fonts.

> The folder structure should be maintained. Additional folders may be introduced if necessary.

---

## 4. Routing & Layout Rules

- Follow Next.js App Router conventions:
    - `layout.tsx`
    - `page.tsx`
    - `loading.tsx`
    - `error.tsx`
    - `not-found.tsx`

- **Server Components are the default.**
- Use `"use client"` only when:
    - Local state is required
    - Event handlers are needed
    - Browser APIs are used

---

## 5. Code Conventions

- Avoid monolithic code.  
  Prefer modular and composable architecture.

- Pages should act as composition layers.
    - Business logic and UI should be separated into components and hooks.

- If a function is reused 3 or more times:
    - Extract it into `lib/` (pure logic)
    - Or `hooks/` (if React-dependent)

- Use `next/image` for all images.

- Use memoization (`useMemo`, `useCallback`, `React.memo`) when dealing with expensive computations to prevent unnecessary re-renders.

---

## 6. Styling Conventions

- Use TailwindCSS for styling.
- Apply conditional styles via `className`.
- Define brand colors in `global.css` using CSS variables.
    - This ensures easy support for dark mode or theme switching.

- Use Motion for animation effects.
    - Scroll-triggered animations are encouraged where appropriate.

---

## 7. MSW Strategy

- MSW handlers are organized by domain.
- The mock structure mirrors the real API domain structure.
- This ensures maintainability and clarity when switching between mock and real APIs.