# Google Play Store Listing — Stack - Block Tower

## App Identity
- **App Title (19/30 chars):** `Stack - Block Tower`
- **Package Name:** `com.minutetoplay.stack_blocktower`
- **Category:** Games > Arcade
- **Content Rating:** Everyone
- **Orientation:** Portrait (9:16)
- **Offline Playable:** Yes (core gameplay, levels, shop, and local records work offline)

## Short Description (78/80 chars)
Stack colorful 3D blocks sky-high! Time perfect drops, build combos & beat levels.

## Full Description
How high can you build? **Stack - Block Tower** is a crisp, colorful arcade stacking game built for quick reflexes and satisfying precision.

Tap anywhere at the right moment to drop moving glossy blocks onto your tower. Every perfectly aligned drop keeps your block full width, triggers sparkling combo celebrations, and boosts your score with huge streak bonuses. Miss slightly and the excess slice tumbles away—making your next target even trickier!

### Game Modes
- **Classic Mode:** Build the tallest possible tower with clean, escalating speed and chase your personal best.
- **Endless Mode:** Push your precision to the limit with progressive speed milestones and cosmic skies.
- **Level Mode:** Conquer 24 handcrafted target levels, earn up to 3 stars per stage, and unlock exclusive rewards.

### Features
- Smooth 60 FPS glossy 3D block rendering with dynamic camera tracking
- Perfect Stack combo system with ascending musical chimes and bonus points:
  - Normal stack: +1 point
  - Perfect stack: +5 points
  - 3-streak combo: +10 bonus points
  - 5-streak combo: +25 bonus points
  - 10-streak combo: +50 bonus points
- Cosmetic Shop with Block Skins, Background Themes, and Special Effects earned purely through coins
- 7-Day Daily Rewards calendar with consecutive login bonuses
- Customizable Music, SFX, Vibration, Graphics Quality (Low / Medium / High), and Language settings
- Optional Rewarded Ads for second-chance Revives and bonus Coins (never interrupts active gameplay)

### Store Graphic Assets Included
- `playstore_assets/icon_512.png` (512 × 512 px, PNG)
- `playstore_assets/feature_graphic_1024x500.png` (1024 × 500 px, PNG)

### Suggested Screenshot Sequence (9:16 Phone)
1. **Splash / Hero:** Stack - Block Tower logo rising above glossy colorful blocks and bright sky.
2. **Active Gameplay:** Mid-stack action showing crisp combo callout, dashed target line, and tall tower.
3. **Level Selection:** Grid of unlocked golden 3-star levels and upcoming challenges.
4. **Cosmetic Shop:** Glossy block skins, themes, and gift reward banner.
5. **Endless Mode:** Cosmic skyline tower with infinity badge and milestone glow.
6. **Game Over / Share:** Score summary card with personal best and scattered fallen blocks.

## Release Notes (v1.0.0)
- Initial release of Stack - Block Tower
- Classic, Endless, and 24-Level progression modes
- Cosmetic Shop, 7-Day Daily Rewards, and Local Records leaderboard
- Independent Music, Sound Effects, Vibration, and Graphics Quality controls

## AdMob Configuration Summary
- **App ID:** `ca-app-pub-6160291948538914~4479504624` (declared in `AndroidManifest.xml`)
- **Banner Unit ID:** `ca-app-pub-6160291948538914/2009932575`
- **App Open Unit ID:** `ca-app-pub-6160291948538914/9696850904`
- **Interstitial Unit ID:** `ca-app-pub-6160291948538914/6133010418`
- **Rewarded Interstitial Unit ID:** `ca-app-pub-6160291948538914/7254520390`
- **Rewarded Unit ID:** `ca-app-pub-6160291948538914/4287932931`
- Debug builds automatically select Google's official test ad unit IDs in `AdConfig.kt`. Release builds bind to the configured production unit IDs above.

## Privacy Policy & Data Safety Checklist
- **Collected Data (with AdMob enabled):** Advertising ID, approximate IP/region, and ad interaction diagnostics via Google Mobile Ads SDK.
- **Core Gameplay Data:** Scores, coins, unlocked levels, shop cosmetics, daily rewards, and settings are stored locally on-device.
- **Permissions Used:** `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`.
- **Policy Compliance:** No broad storage permissions, no deceptive ads during active gameplay, optional rewarded ads only, title under 30 characters with zero buzzwords or emojis.
