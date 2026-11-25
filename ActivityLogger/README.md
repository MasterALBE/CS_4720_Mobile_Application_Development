# Activity Logger - Live Sensor & Step Counter App

Activity Logger is an Android app built with Kotlin, Jetpack Compose, Room Database, and Android Sensor Manager. It displays real-time accelerometer coordinates ($x, y, z$), tracks daily steps across hardware and software sensor fallback modes, requests runtime permissions respectfully, and visualizes step history using a custom Jetpack Compose Canvas bar chart.

---

## 1. Step Counting Architecture & Threshold Choice

### Dual Step Detection Strategy
1. **Hardware Step Counter (`Sensor.TYPE_STEP_COUNTER`)**:
   - Used when available on device and `ACTIVITY_RECOGNITION` runtime permission is granted.
   - Calibrates against the initial baseline steps taken since phone boot to calculate exact steps taken today (`YYYY-MM-DD`).
2. **Software Accelerometer Fallback (`Sensor.TYPE_ACCELEROMETER`)**:
   - Active on emulators, older loaner tablets, or when hardware step counter permission is denied/unavailable.
   - Guarantees the app never crashes due to missing hardware sensors.

### How the Accelerometer Threshold Was Chosen
- **Baseline Gravity**: At rest, a phone experiences Earth's gravity magnitude $mag = \sqrt{x^2 + y^2 + z^2} \approx 9.81 \, m/s^2$.
- **Signal Filtering**: Raw acceleration is smoothed using an exponential moving average low-pass filter ($\alpha = 0.20$):
  $$\text{smoothedMag} = \alpha \cdot \text{rawMag} + (1 - \alpha) \cdot \text{smoothedMag}$$
- **Peak Threshold ($11.8 \, m/s^2$)**: Human walking motion produces vertical impact peaks typically between $11.5 \, m/s^2$ and $14.0 \, m/s^2$. A threshold of **$11.8 \, m/s^2$** was selected through testing: it is high enough to ignore subtle hand jitters/tilts while sensitive enough to count normal steps accurately.
- **Hysteresis & Cooldown**: A minimum time interval of **$300 \, ms$** is enforced between steps (preventing double counts for a single stride), and acceleration magnitude must drop below **$10.5 \, m/s^2$** to re-arm the peak detector.

---

## 2. Testing Movement with Virtual Sensors on Emulator

To test the accelerometer step counting on an Android Studio Emulator:
1. Run the app on the emulator.
2. Open **Extended Controls** by clicking the three dots (`...`) icon on the emulator sidebar.
3. Select **Virtual Sensors** $\rightarrow$ **Accelerometer**.
4. Adjust the **X**, **Y**, or **Z** position sliders, or click and drag the 3D phone model to simulate movement and walking motion.
5. Observe the **Live Sensor Screen**:
   - Real-time $x, y, z$ values update dynamically.
   - Spiking acceleration above $11.8 \, m/s^2$ increments today's step count in real time.

---

## 3. Respectful Runtime Permission Handling

- **Delayed Prompt**: The `ACTIVITY_RECOGNITION` permission is requested only when the user reaches the step-tracking feature, not at app launch.
- **Plain Sentence Explanation**: Users receive a plain single-sentence explanation dialog before the system permission prompt:
  > *"Activity Recognition permission is required to access your device's built-in hardware step counter sensor for precise step tracking."*
- **Graceful Degradation**: If the user denies the permission:
  - The app continues running smoothly without crashing.
  - Live accelerometer $x, y, z$ coordinates remain active.
  - Step counting falls back to the accelerometer software algorithm.
  - A card informs the user that hardware step counting is unavailable and provides a direct button to open system **Settings**.

---

## 4. Battery Safety & Sensor Lifecycle

- Sensor listeners are registered in `onResume()` and unregistered in `onPause()`.
- Unregistering sensors when leaving the app prevents background battery drain.

---

## 5. Daily History & Canvas Bar Chart

- Daily step totals are stored per date (`YYYY-MM-DD`) in a Room Database.
- The **Daily History** tab lists logs newest-first.
- A custom **Compose Canvas Bar Chart** draws vertical rectangles proportional to step totals for past days, complete with date labels and numerical step counts above each bar.
