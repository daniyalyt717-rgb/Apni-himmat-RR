# Apni Himmat RR — Standalone Progressive Web App (PWA)

Founded by **Ragib Rehan** • **Rehan Foundation**

This folder is a complete, mobile-first, standalone **Progressive Web App (PWA)** ready to host directly on **Netlify** or **GitHub Pages** and install onto Android phones in full-screen app mode.

## Files Included
- `index.html` — Complete single-page PWA (HTML + Tailwind CSS + JavaScript) with all screens, auth, Founder/About photo upload (`+` icon), Course Player with quizzes & certificates, Hiring Hub, Jobs, Teacher Studio, Admin/Brand Settings, dark/light themes, and English / اردو (RTL) / العربية (RTL) / हिन्दी switching.
- `manifest.json` — Standalone full-screen Android Home Screen configuration.
- `sw.js` — Offline-capable Service Worker.
- `icons/` — Custom Double RR app icons (`192x192`, `512x512`) and Founder portrait (`founder-ragib-rehan.jpg`).
- `assets/` — Course, hiring, and mission banner art.

## 1. Deploy to Netlify (Easiest — 30 Seconds)
1. Go to https://app.netlify.com/drop
2. Drag and drop the entire **`pwa`** folder onto the page.
3. Open the generated `https://...netlify.app` URL on your Android phone in Chrome.
4. Tap the **⋮** menu → **Add to Home screen / Install app**.

## 2. Deploy to GitHub Pages
1. Upload the contents of the **`pwa`** folder to the root of a GitHub repository.
2. Go to **Settings → Pages → Build and deployment**.
3. Select **Deploy from a branch** (`main` / `/root`) and save.

## 3. Connect Your Own Firebase Project (Optional)
Open `index.html`, search for `const FIREBASE_CONFIG =`, and paste your Firebase Web App config from **Firebase Console → Project Settings → Your apps → Web**. Enable **Email/Password** and **Google** in Firebase Authentication.

Until you paste your Firebase config, the app automatically runs in **Local Demo Mode** using `localStorage`, so Sign-Up, Login, User ID generation, Profile editing, Founder photo upload, App Logo upload, courses, quizzes, and certificates all work immediately without errors.
