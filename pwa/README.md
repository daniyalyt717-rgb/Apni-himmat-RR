# Apni Himmat RR — Standalone Progressive Web App (PWA)

**Apni Himmat RR (अपनी हिम्मत आरआर)** • **Ragib Rehan (रागिब रेहान)**

This folder is a complete, mobile-first, standalone **Progressive Web App (PWA)** ready to host directly on **Netlify** or **GitHub Pages** and install onto Android phones in full-screen app mode.

## Files Included
- `index.html` — Single-page PWA (HTML + Tailwind CSS + JavaScript) with sleek animated glowing Splash Screen, official RR Apni Himmat logo, fixed Android mobile vertical scrolling, all screens (Home, AI Masterclass, Courses, Player/Quizzes/Certificates, Hiring Hub, Jobs, My Study, Notifications, Teacher Studio, Admin & Brand Settings, About/Founder, Profile), Login/Sign-Up with unique User ID, dark/light themes, and English / اردو (RTL) / العربية (RTL) / हिन्दी switching.
- `manifest.json` — Standalone full-screen Android Home Screen configuration (`192x192` & `512x512` icons).
- `sw.js` — Offline-capable Service Worker (`v2`).
- `icons/` — Official RR Apni Himmat logo (`logo-official.png`, `icon-192.png`, `icon-512.png`, `favicon.png`).
- `assets/` — Course, hiring, and mission banner artwork.

## 1. Deploy to Netlify (30 Seconds)
1. Go to https://app.netlify.com/drop
2. Drag and drop the entire **`pwa`** folder onto the page.
3. Open the generated `https://...netlify.app` URL on your Android phone in Chrome.
4. Tap **⋮ → Add to Home screen / Install app**.

## 2. Deploy to GitHub Pages
1. Upload the contents of the **`pwa`** folder to the root of a GitHub repository.
2. Go to **Settings → Pages → Build and deployment**.
3. Select **Deploy from a branch** (`main` / `/root`) and save.

## 3. Connect Your Own Firebase Project (Optional)
Open `index.html`, search for `const FIREBASE_CONFIG =`, and paste your Firebase Web App config from **Firebase Console → Project Settings → Your apps → Web**. Until then, the app runs seamlessly in **Local Demo Mode** using `localStorage`.
