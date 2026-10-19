# BiteWise — Multi-Role Authentication & Role-Tailored Dashboards

BiteWise is introducing a strict, enterprise-grade authentication gate with zero guest access, role-based registration for three distinct user types (**Mall Admin**, **Food Vendor**, and **Customer**), an administrative vendor approval workflow, and role-tailored dashboard experiences.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Choices from Phase 1:**
> - **Zero Guest Access**: The app enforces a strict authentication gate on cold launch. Every user must have a registered account and log in manually.
> - **Three Distinct User Roles**:
>   1. **Mall Admin**: Manages the shopping mall food court, oversees all counter stalls, and reviews/approves vendor sign-up applications.
>   2. **Food Vendor**: Manages their specific counter (live wait time/queue levels, menu items, prices, dietary tags, and promotional discounts).
>   3. **Customer**: Explores food courts, compares prices, navigates the interactive floor map, and manages multi-vendor split-bill trays.
> - **Vendor Approval Workflow**: When a Food Vendor signs up, their account is flagged as `PENDING_APPROVAL`. The designated Mall Admin must approve the registration before the vendor can manage their counter.
> - **Role-Tailored Dashboards**: After sign-in, users land on an interface custom-crafted for their role rather than a generic shared screen.
> - **Credential Entry**: Clean manual credential input for email and password on login and sign-up forms.

---

## 1. Overview & Role Scenarios

### 1. Mall Admin Experience
- **Overview & Health Metrics**: Real-time stats on total stalls open, average queue time across the food court, and active promotional banners.
- **Vendor Registration Review**: Approval queue to review pending vendor applications, assign official stall numbers (e.g., FC-109), and approve or reject access.
- **Food Court Stalls Directory**: View and manage all counters operating within their shopping mall.
- **Mall Broadcasts**: Post announcements (e.g., "Food Court Renovation in Zone C", "Weekend Gourmet Fest").

### 2. Food Vendor Experience
- **Counter Queue Telemetry**: Single-tap sliders to adjust live customer wait times and crowd status (Quick <5m, Moderate 5-15m, Peak Rush >15m).
- **Menu & Price Management**: Add new dishes, adjust prices, set discount rates, update portion weights (grams) and calorie info, and toggle item availability.
- **Dietary Classifications**: Tag dishes as Pure Veg, Non-Veg, Vegan, Jain-Friendly, or Gluten-Free.
- **Flash Deals**: Create and launch time-limited discount vouchers and promo codes.

### 3. Customer Experience
- Complete food court discovery, multi-counter price and value matrix, interactive 2D canvas floor map, and multi-vendor split-bill calculator.

---

## 2. Authentication & Navigation Architecture

```
                               ┌────────────────────────┐
                               │  Cold Launch Auth Gate │
                               │ (Zero Guest Browsing)  │
                               └───────────┬────────────┘
                                           │
                        ┌──────────────────┴──────────────────┐
                        ▼                                     ▼
             ┌─────────────────────┐               ┌─────────────────────┐
             │    Login Screen     │               │   Sign-Up Screen    │
             │ (Manual Email/Pass) │               │   (Role Selection)  │
             └──────────┬──────────┘               └──────────┬──────────┘
                        │                                     │
                        │ Authenticated Session               ▼
                        │                      [Customer]     -> Active immediately
                        │                      [Mall Admin]   -> Active immediately
                        │                      [Food Vendor]  -> Pending Approval
                        ▼
       ┌─────────────────────────────────────────────────────────────┐
       │                  Role-Based Route Dispatcher                │
       └───────────────┬──────────────────────┬──────────────────────┘
                       │                      │                      │
        [MALL_ADMIN]   ▼       [FOOD_VENDOR]  ▼         [CUSTOMER]   ▼
      ┌─────────────────────┐┌─────────────────────┐┌─────────────────────┐
      │ Mall Admin Dashboard││   Vendor Dashboard  ││  Customer Experience│
      │ • Stalls Health     ││ • Live Wait & Crowd ││ • Food Courts Tab   │
      │ • Vendor Approvals  ││ • Menu Item Manager ││ • Compare Matrix    │
      │ • Stalls Directory  ││ • Flash Promo Editor││ • Floor Map Canvas  │
      │ • Mall Broadcasts   ││ • Stall Profile     ││ • Split Tray Cart   │
      └─────────────────────┘└─────────────────────┘└─────────────────────┘
```

---

## 3. Data Strategy & Supabase Schema Extensions

### Extended `users` Table
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL, -- 'MALL_ADMIN', 'FOOD_VENDOR', 'CUSTOMER'
    mall_id UUID REFERENCES malls(id) ON DELETE SET NULL,
    vendor_id UUID REFERENCES vendors(id) ON DELETE SET NULL,
    proposed_stall_name VARCHAR(255),
    proposed_cuisine VARCHAR(100),
    status VARCHAR(50) DEFAULT 'ACTIVE', -- 'ACTIVE', 'PENDING_APPROVAL', 'REJECTED'
    created_at TIMESTAMPTZ DEFAULT NOW()
);
```

### Initial Pre-Registered Credentials for Testing
- **Mall Admin**: `admin@grandgalleria.com` / `admin123` (Admin for Grand Galleria Food Court)
- **Food Vendor**: `vendor@biryanispice.com` / `vendor123` (Vendor for Biryani & Spice Co.)
- **Customer**: `alex@bitewise.com` / `customer123` (Regular Diner)

---

## 4. Phased Agile Sprint Implementation

1. **Sprint 1: Auth Models, State & Session Management**
   - Define `User`, `UserRole` (`MALL_ADMIN`, `FOOD_VENDOR`, `CUSTOMER`), and `AccountStatus` (`ACTIVE`, `PENDING_APPROVAL`, `REJECTED`).
   - Add session state management in `BiteWiseRepository` and `BiteWiseViewModel`.
   - Update `supabase_schema.sql` with the `users` table and approval constraints.

2. **Sprint 2: Strict Login & Multi-Role Sign-Up Screens**
   - Create `LoginScreen`: email/password validation, error handling, and link to sign-up.
   - Create `SignUpScreen`: name, email, password, role radio selector, and dynamic fields (mall selector for admins, proposed stall name & cuisine for vendors).
   - Enforce pending approval notification for newly registered vendors.

3. **Sprint 3: Food Vendor Dashboard**
   - Live queue slider and crowd level selector for the vendor's assigned counter.
   - Menu management interface (add dish, edit price, update dietary tags, toggle availability).
   - Promo offer creator for their stall.

4. **Sprint 4: Mall Admin Dashboard**
   - Food court statistics header (stalls open, average wait times).
   - Pending Vendor Approvals card list with "Approve" (creates or links stall) and "Reject" buttons.
   - Food court counter roster and stall configuration.

5. **Sprint 5: Customer Flow Preservation & Verification**
   - Ensure the customer role retains all previously built features (Price Matrix, Floor Map Canvas, Split Tray).
   - Add user logout action in top bar for all roles.
   - Run compilation and Robolectric unit tests to verify role gating and state transitions.
