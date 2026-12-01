School Software - Android App (WebView)
========================================
এই অ্যাপটি আলাদা ডাটাবেস রাখে না। এটি স্কুলের কম্পিউটারে চলা সফটওয়্যারের সাথে
Wi-Fi এর মাধ্যমে যুক্ত হয়। তাই কম্পিউটারে সফটওয়্যার চালু থাকতে হবে।

১) কম্পিউটারে (একবার)
   - school-software ফোল্ডারের  start-network.bat  চালান (start.bat নয়)।
   - Windows Firewall এর প্রশ্ন এলে "Allow access" দিন।
   - কম্পিউটারের IP জানতে Command Prompt এ  ipconfig  লিখুন,
     "IPv4 Address" দেখুন (যেমন 192.168.0.105)।

২) APK বানানো (একবার, Android Studio লাগবে)
   - https://developer.android.com/studio থেকে Android Studio ইনস্টল করুন।
   - File > Open থেকে এই school-app ফোল্ডারটি খুলুন, Gradle sync শেষ হতে দিন (ইন্টারনেট লাগবে)।
   - Build > Build Bundle(s) / APK(s) > Build APK(s)
   - তৈরি হবে: app/build/outputs/apk/debug/app-debug.apk

৩) ফোনে ইনস্টল
   - app-debug.apk ফোনে কপি করে ওপেন করুন (প্রয়োজনে "Install unknown apps" চালু করুন)।
   - অ্যাপ খুললে Server address চাইবে: http://কম্পিউটারের-IP:8000  (যেমন http://192.168.0.105:8000)
   - ফোন ও কম্পিউটার একই Wi-Fi এ থাকতে হবে।
   - ঠিকানা পরে বদলাতে চাইলে উপরের ডান কোণের মেনু (⋮) > Server address।

কাজ করে: লগইন, সব পেজ, ছবি/লোগো আপলোড, ব্যাকআপ ডাউনলোড (Downloads ফোল্ডারে),
প্রিন্ট (মার্কশিট/অ্যাডমিট কার্ড - Android এর print বা "Save as PDF" দিয়ে)।

বিকল্প: Android Studio ছাড়া (GitHub দিয়ে অনলাইনে APK বানানো)
   - github.com এ বিনামূল্যে অ্যাকাউন্ট খুলে নতুন repository বানান।
   - এই school-app ফোল্ডারের সব ফাইল (লুকানো .github ফোল্ডারসহ) repository তে আপলোড করুন।
   - Actions ট্যাব > "Build APK" > Run workflow চাপুন, ৫-১০ মিনিট অপেক্ষা করুন।
   - শেষ হলে ওই run এর নিচে Artifacts থেকে school-software-apk ডাউনলোড করুন (জিপ, ভেতরে app-debug.apk)।
