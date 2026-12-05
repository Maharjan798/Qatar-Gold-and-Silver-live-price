# Qatar Gold & Silver Live - API Architecture & Configuration Documentation

## 1. Supported API Providers & Overview

This application is built with a pluggable, provider-agnostic architecture:
- **Primary Precious Metals Provider**: [GoldAPI.io](https://www.goldapi.io) (LBMA & NYMEX live spot precious metals quotes)
  - Also compatible with **Metals-API**, **Metals.dev**, or any custom backend proxy conforming to the `MetalsApiService` interface.
- **Real-Time Currency Provider**: [Open ExchangeRate-API](https://open.er-api.com/) & [Frankfurter](https://api.frankfurter.dev/)
  - Live USD to Qatari Riyal (`USD/QAR`) real market rate.

---

## 2. API Signup & Key Generation

1. Visit [GoldAPI.io](https://www.goldapi.io)
2. Click **Get Free API Key** (Provides 100 free requests/month for testing, with scalable paid tiers for live second-by-second streaming / tick data).
3. Copy your API Token (e.g., `goldapi-xxxxxxxxxxxxxxx-xxxx`).
4. (Optional) For currency conversion, `open.er-api.com` is open and free without an API key; an enterprise key from ExchangeRate-API can also be configured.

---

## 3. Environment Variables Configuration

Set these variables in the **AI Studio Secrets panel** or in your local `.env` file:

```env
# Precious Metals API
METALS_API_BASE_URL=https://www.goldapi.io/api/
METALS_API_KEY=YOUR_GOLDAPI_KEY_HERE

# Currency Exchange API
CURRENCY_API_BASE_URL=https://open.er-api.com/v6/
CURRENCY_API_KEY=
```

*Note: In the app, you can also view connection diagnostics and test or override the API key at runtime via the **Admin & Debug** screen (`Settings -> Admin & Debug`).*

---

## 4. Required API Endpoints

### A. Spot Gold (XAU/USD)
- **Method**: `GET`
- **URL**: `https://www.goldapi.io/api/XAU/USD`
- **Headers**:
  - `x-access-token`: `<METALS_API_KEY>`
  - `Content-Type`: `application/json`

### B. Spot Silver (XAG/USD)
- **Method**: `GET`
- **URL**: `https://www.goldapi.io/api/XAG/USD`
- **Headers**:
  - `x-access-token`: `<METALS_API_KEY>`
  - `Content-Type`: `application/json`

### C. Live Currency Rates (USD/QAR)
- **Method**: `GET`
- **URL**: `https://open.er-api.com/v6/latest/USD`
- **Headers**: None required (free public endpoint)

---

## 5. Example Real API Responses

### Spot Gold (`/api/XAU/USD`):
```json
{
  "timestamp": 1727702881,
  "metal": "XAU",
  "currency": "USD",
  "exchange": "LBMA",
  "symbol": "FOREX:XAUUSD",
  "prev_close_price": 2658.40,
  "open_price": 2659.10,
  "low_price": 2650.20,
  "high_price": 2673.80,
  "open_time": 1727654400,
  "price": 2663.25,
  "ch": 4.85,
  "chp": 0.18,
  "ask": 2663.50,
  "bid": 2663.00,
  "price_gram_24k": 85.626,
  "price_gram_22k": 78.490,
  "price_gram_21k": 74.922,
  "price_gram_20k": 71.355,
  "price_gram_18k": 64.219,
  "price_gram_16k": 57.084,
  "price_gram_14k": 49.948,
  "price_gram_10k": 35.677
}
```

### Live Exchange Rates (`/v6/latest/USD`):
```json
{
  "result": "success",
  "provider": "https://www.exchangerate-api.com",
  "time_last_update_utc": "Thu, 02 Oct 2026 00:00:01 +0000",
  "time_next_update_utc": "Fri, 03 Oct 2026 00:00:01 +0000",
  "base_code": "USD",
  "rates": {
    "USD": 1,
    "QAR": 3.6415,
    "AED": 3.6725,
    "SAR": 3.7500
  }
}
```

---

## 6. Secure Production Proxy Architecture

To satisfy strict production security guidelines (preventing client-side API key exposure in production builds):

```
┌─────────────────────────┐
│   Android Client App    │
│ (No secrets hardcoded)  │
└───────────┬─────────────┘
            │  HTTPS Requests (No API key needed)
            ▼
┌─────────────────────────┐
│  Secure Backend Proxy   │  <-- Stores METALS_API_KEY in Cloud Secrets Manager
│ (e.g. Node.js on Cloud  │      Caches ticks, respects provider rate limits
│  Run / Cloud Function)  │
└───────────┬─────────────┘
            │  Authenticated Upstream Calls
            ▼
┌─────────────────────────┐
│    Precious Metals API  │
│      (GoldAPI.io)       │
└─────────────────────────┘
```

### Minimal Backend Proxy (Node.js / Express):
```javascript
const express = require('express');
const axios = require('axios');
const app = express();

const GOLD_API_KEY = process.env.METALS_API_KEY;

app.get('/api/:symbol/:currency', async (req, res) => {
  try {
    const { symbol, currency } = req.params;
    const response = await axios.get(`https://www.goldapi.io/api/${symbol}/${currency}`, {
      headers: { 'x-access-token': GOLD_API_KEY }
    });
    res.json(response.data);
  } catch (error) {
    res.status(error.response?.status || 500).json(error.response?.data || { error: error.message });
  }
});

app.listen(8080, () => console.log('Proxy running on port 8080'));
```

---

## 7. Rate Limits & Free vs Paid Considerations

| Tier | Request Limit | Refresh Strategy |
|---|---|---|
| **GoldAPI Free** | 100 requests/month | Best for validation and testing; app caches last known tick. |
| **GoldAPI Business/Pro** | 5,000 – 50,000/mo | Polling interval 15s–60s during trading hours. |
| **GoldAPI Enterprise / WebSocket** | Real-time stream | Sub-second tick pushing. |

**Intelligent Client Throttling**:
The Android app separates the UI tick loop (runs every 1 second updating Qatar time and elapsed counter) from network requests (throttles network fetching with exponential backoff on HTTP 429/5xx and caches all real market data in Room DB).
