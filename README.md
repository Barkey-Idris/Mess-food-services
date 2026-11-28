🍽️ MessQ

Skip the queue. Eat on time. MessQ is an Android app that helps hostel students beat the mess/canteen rush. 
See how crowded the mess is right now, book a dining slot, pre-order your meal, pay, and collect it with a token, all from your phone.


✨ Features
Live crowd status: occupancy ring (Low / Moderate / Busy), people in queue, and estimated wait time.
Crowd forecast: a chart of busy hours so you can pick a quieter time.
Menu and pre-order: Breakfast, Lunch, Snacks and Dinner, with search, veg-only filter, ratings and a cart.
Slot booking: pick a time with free seats; one slot per student, easy cancel and rebook.
Online or on-pickup payment: pay with PhonePe, Paytm, Google Pay or a bank UPI app, or pay cash when you collect.
QR scan to pay: scan a UPI QR code and open your chosen payment app.
Order tracking: token number with Placed → Preparing → Ready status and your place in line.
Notifications: get alerted when your order is ready.
Meal subscription: weekly or monthly plan built around your favourite dishes, shown on your profile.
Profile: set a photo from the gallery or camera, switch language (Arabic / English), and view order history.
Help and support: a quick guide and a contact button.
🛠️ Tech stack
Area	Choice
Language	Kotlin 1.9
UI	Jetpack Compose, Material 3
Architecture	MVVM (ViewModel + Compose state)
QR scanning	Google Code Scanner (ML Kit), no camera permission needed
Payments	UPI intents (PhonePe, Paytm, Google Pay, bank apps)
Min / Target SDK	24 / 34

📁 Project structure
app/src/main/java/com/messq/app/
├── MainActivity.kt     # entry point, navigation shell, theme, RTL handling
├── MessViewModel.kt    # data models, state, live crowd simulation, orders
├── Screens.kt          # Home, Menu, Slots, Orders
├── Screens2.kt         # Splash, Login, Track order
└── Screens3.kt         # Profile, Cart and payment, Subscription, Notifications, Help, language

🚀 Getting started
Clone the repo: git clone  https://github.com/Barkey-Idris/Mess-food-services.git/MessQ.git
Open the folder in Android Studio (Koala or newer) and let Gradle sync.
Run on a device or emulator. Test QR scan and UPI payments on a real phone with the payment apps installed.
⚙️ Configuration
Payee UPI ID: change messq.canteen@upi in CartScreen (Screens3.kt) to your canteen's real UPI ID.
Language: the default is English; users switch to Arabic from the splash screen or the Profile tab.

⚠️ Current limitations
Crowd, queue and order data are simulated in memory for demo purposes.
Login accepts any password, and the profile photo, subscription and orders are not saved after the app closes.
Online payments are marked paid when the payment app reports success. Production use needs server-side payment verification.
🗺️ Roadmap
[ ] Firebase Authentication, Firestore and Cloud Messaging (real-time queues and push notifications)
[ ] Admin dashboard for mess staff to manage menu, orders and capacity
[ ] Subscription billing and meal credits
[ ] QR token for order pickup
[ ] Ratings and feedback per dish
