# BiteWise — Cloud-Based Food Court Price Comparison System

[![Android](https://img.shields.io/badge/Platform-Android%20API%2024%2B-green.svg)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-blue.svg)](https://developer.android.com/jetpack/compose)
[![Supabase](https://img.shields.io/badge/Database-Supabase%20PostgreSQL-3ECF8E.svg)](https://supabase.com)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-orange.svg)](https://developer.android.com/topic/architecture)

**BiteWise** is an intelligent, cloud-enabled food court price comparison and group dining platform designed for shopping malls and culinary hubs. It solves the everyday food court dilemma of wandering stall-to-stall to compare menu pricing, portion weights, dietary options, and wait times.

Designed as an M.Sc. Computer Science cloud computing portfolio project showcasing modern mobile architecture, RESTful API integration, and database design.

---

## Key Features

1. **Multi-Counter Price & Value Matrix**:
   - Compare dishes across competing food court counters simultaneously.
   - Dynamic identification of **"Cheapest"**, **"Top Rated"**, and **"Best Value"** (lowest ₹ per 100 grams).
   - Real-time sort by lowest price, highest rating, value score, or fastest preparation time.

2. **Smart Dietary Badges**:
   - Verified tags for **Pure Veg**, **Non-Veg**, **Vegan**, **Jain-Friendly**, and **Gluten-Free**.
   - Instant filtering so dietary-conscious diners find compliant meals immediately.

3. **Interactive Food Court Floor Plan (Map)**:
   - High-fidelity 2D Canvas map of the food court layout.
   - Stalls color-coded with live queue telemetry:
     - 🟢 **Quick** (< 5 mins wait)
     - 🟡 **Moderate** (5–15 mins wait)
     - 🔴 **Peak Rush** (> 15 mins wait)
   - Tap any counter to inspect stall details, menu, and location.

4. **Multi-Vendor Basket & Split-Bill Calculator**:
   - Combine dishes from 3 different food counters in a single dining session.
   - Assign individual items to specific diners (e.g. Alex, Maya, Sam).
   - Automatic bill calculation with customizable tax and hospitality tip percentages.
   - Toggle between **"By Assigned Items"** and **"Split Equally"** with single-tap clipboard export.

5. **Cloud Backend & Offline-First Resilience**:
   - Native integration with **Supabase PostgreSQL** via PostgREST endpoints.
   - Resilient local fallback cache pre-populated with realistic food courts, so the app functions instantly even offline or before cloud credentials are configured.

6. **Admin Stall & Queue Tuner**:
   - Quick sliders to adjust stall wait times and crowd levels on the fly.
   - Immediate visual feedback across the comparison table and interactive floor map.

---

## Architecture

```
┌────────────────────────────────────────────────────────────────────────┐
│                        BiteWise Android Client                         │
│                                                                        │
│  ┌───────────────────────┐  ┌────────────────────┐  ┌───────────────┐  │
│  │    Food Courts Tab    │  │  Comparison Engine │  │ Floor Plan    │  │
│  │ (Directory, Offers)   │  │ (Dietary/Value)    │  │ Canvas Map    │  │
│  └───────────┬───────────┘  └──────────┬─────────┘  └───────┬───────┘  │
│              │                         │                    │          │
│              ▼                         ▼                    ▼          │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                     BiteWiseViewModel (MVVM)                     │  │
│  │    (Reactive StateFlow: filtering, search, cart, split bill)     │  │
│  └──────────────────────────────────┬───────────────────────────────┘  │
│                                     │                                  │
│                                     ▼                                  │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                       BiteWise Repository                        │  │
│  │        (Supabase PostgREST Client ◄──────► Local Cache)          │  │
│  └──────────────────┬───────────────────────────────┬───────────────┘  │
└─────────────────────┼───────────────────────────────┼──────────────────┘
                      │                               │
                      ▼                               ▼
       ┌──────────────────────────────┐ ┌──────────────────────────────┐
       │     Supabase GoTrue Auth     │ │     Supabase PostgreSQL      │
       │ (OAuth Social / Profile Sync)│ │   (PostgREST v1 Endpoints)   │
       └──────────────────────────────┘ └──────────────────────────────┘
```

---

## Supabase PostgreSQL Setup

1. Create a free project at [supabase.com](https://supabase.com).
2. Navigate to the **SQL Editor** in your Supabase dashboard.
3. Copy and run the entire script from `supabase_schema.sql` included in this repository.
4. Obtain your **Project URL** and **anon public API Key** from **Project Settings > API**.
5. In AI Studio, add these to the **Secrets** panel (or locally in `.env`):
   ```
   SUPABASE_URL=https://your-project.supabase.co
   SUPABASE_ANON_KEY=your-anon-publishable-key
   ```

---

## Tech Stack

- **Language**: Kotlin 2.0
- **UI Toolkit**: Jetpack Compose with Material Design 3
- **Networking**: Retrofit 2, OkHttp 3, Moshi (JSON serialization)
- **Database**: PostgreSQL on Supabase (PostgREST)
- **Local Persistence**: Memory / Flow reactive cache layer
- **Testing**: Robolectric, JUnit 4, Compose UI Testing

---

## License

MIT License — Portfolio Project.
