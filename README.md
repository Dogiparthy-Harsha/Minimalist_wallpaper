# Time Circles Live Wallpaper

A minimalist Android Live Wallpaper that visualizes the passage of time through a grid of circles. It helps you stay mindful of how much of your week, month, or year has passed.

## ✨ Features

- **Three Modes:**
  - **Week:** 7 circles (Monday to Sunday).
  - **Month:** Circles for each day of the current month.
  - **Year:** 365/366 circles for a big-picture view.
- **Visual Feedback:**
  - 🔴 **Red Circles:** Days that have already passed.
  - 🔘 **Gray Circles:** Future days.
  - ⚪ **Pulsing White Circle:** Today.
- **Live Progress:** Shows the exact percentage of the current period completed.
- **AMOLED Friendly:** Pure black background to save battery on OLED screens.
- **Interactive:** Tap the "WEEK", "MONTH", or "YEAR" labels at the top to switch modes. Your selection is saved automatically.

## 🚀 How to Use

1. **Install the app:** Deploy the project to your Android device.
2. **Open the app:** Tap the "Set Time Circles Wallpaper" button in the app.
3. **Set as Wallpaper:** Choose "Set wallpaper" and select Home screen or Lock screen.
4. **Switch Modes:** Tap the labels at the top of your home screen to change between Week, Month, and Year views.

## 🛠 Technical Details

- Built with Kotlin and the Android `WallpaperService` API.
- Minimal battery consumption (updates only once per day or when the screen is visible).
- No special permissions required except `SET_WALLPAPER`.

## 🎨 Design Philosophy

Inspired by the "Life Calendar," this wallpaper serves as a subtle reminder that time is a finite resource. By seeing the circles fill up, you're encouraged to make the most of every day.
