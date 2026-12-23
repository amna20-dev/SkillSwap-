SkillSwap 🎓


Share Skills. Grow Together.





SkillSwap is a peer-to-peer student skill exchange Android application built with Java, XML (Material Design 3), Firebase, and Cloudflare Workers. It empowers students to offer skills they excel at, discover new skills to learn, exchange requests, receive automated push notifications, and coordinate sessions through real-time in-app chat.

✨ Key Features

• 🔐 Secure Authentication & Session Management: Register, log in, stay signed in across sessions, and reset forgotten passwords via email using Firebase Authentication.
• 🔍 Explore & Live Search Skills: Browse skills shared by fellow students across categories (Programming, Design, Marketing, Languages) with real-time keyword search.
• ➕ Full Skill Management (CRUD): Post new skills with categories and descriptions, and view, edit, or delete your own listed skills anytime.
• 🤝 Skill Exchange Request Workflow: Send personalized skill swap requests (Offered Skill + Message), accept or reject incoming requests, and track live status updates (Pending, Accepted, Rejected).
• 🔔 Automated Push Notifications (Serverless): Receive high-priority Android push notifications when a new request arrives or when your request is accepted/rejected—powered by Cloudflare Workers (Cron + HTTP triggers) and Firebase Cloud Messaging (FCM HTTP v1 API).
• 💬 Real-Time In-App Chat: Once an exchange request is accepted, both students can message each other directly inside the app using Firestore real-time snapshot listeners.
• 👤 Student Profile Management: View account details and update display names dynamically.

🛠️ Tech Stack & Architecture


Layer	Technologies Used
Frontend (Android)
	Java, XML, Material Design 3, RecyclerView, ConstraintLayout
Authentication
	Firebase Authentication (Email & Password)
Database
	Cloud Firestore (NoSQL real-time database with sub-collections)
Push Notifications
	Firebase Cloud Messaging (FCM v1 API) & Cloudflare Workers (Serverless JS)
Version Control
	Git & GitHub

🛠️ Tech Stack & ArchitectureExport to Sheets

📂 Firestore Data Structure

• users/{uid} — Student profile details and device fcmToken
• skills/{skillId} — Offered skills, categories, descriptions, and owner metadata
• requests/{requestId} — Exchange requests (senderId, receiverId, skillName, offeredSkill, status)
	• messages/{messageId} — Real-time chat messages sub-collection for accepted requests

📱 Application Screens

1. Welcome / Onboarding Screen — Branded splash intro with custom SkillSwap logo and quick start action.
2. Login, Sign Up & Forgot Password — Clean, validated authentication flow.
3. Dashboard — Central hub to navigate across Explore, My Skills, Requests, and Profile.
4. Explore Skills — Searchable feed of student-offered skills with instant swap requests.
5. Add & My Skills — Create and manage your personal skill portfolio.
6. Exchange Requests — Separate Incoming and Sent request tabs with Accept, Reject, and Chat with Student actions.
7. Real-Time Chat Screen — Instant messaging interface with sent/received message bubbles.
8. My Profile — Manage student display name and account info.

⚙️ Installation & Setup

1. Clone the repository:bash
git clone https://github.com/amna20-dev/SkillSwap-.git
Use code with caution.
2. Open in Android Studio:
	• Launch Android Studio and select Open an Existing Project.
3. Configure Firebase:
	• Create a project in the Firebase Console.
	• Enable Authentication (Email/Password), Cloud Firestore, and Cloud Messaging.
	• Download your google-services.json file and place it inside the app/ directory.
4. Set Up Cloudflare Worker (Optional for Push Notifications):
	• Deploy the notification worker script to Cloudflare Workers with FIREBASE_PROJECT_ID and FIREBASE_SERVICE_ACCOUNT secrets configured.
5. Build & Run:
	• Sync Gradle and run the app on an Android device or emulator (API 24+).

🔒 Security Note

For security best practices, sensitive configuration files (google-services.json and Firebase service account credentials) are excluded from version control via .gitignore. Add your own Firebase configuration file before building the project.

👩‍💻 Developer

Amna
Computer Science Student | Aspiring Software Developer
GitHub: @amna20-dev
SkillSwap — Share Skills. Grow Together.
