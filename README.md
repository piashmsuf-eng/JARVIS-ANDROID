# 🤖 JARVIS - Android AI Chatbot

> An intelligent, emotionally aware female AI assistant with Groq AI integration

Native Android chatbot app powered by Groq's Llama 3.3 70B model, featuring a warm and charming personality with natural voice output.

![Android](https://img.shields.io/badge/Android-26%2B-green)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-purple)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Latest-blue)

---

## ✨ Features

### 🤖 **Intelligent AI Personality**
- **Female AI Character**: Warm, charming, calm, naturally engaging
- **Emotional Intelligence**: Empathetic and supportive responses
- **Human-like Conversation**: No robotic responses
- **Powered by Groq**: Llama 3.3 70B Versatile model

### 🎙️ **Voice Output**
- **Android TTS**: Natural text-to-speech responses
- **Smart Voice Selection**: Automatically picks female voice
- **Toggle Control**: Enable/disable voice anytime
- **Clean Speech**: Automatically removes markdown/code blocks

### 💬 **Modern Chat Interface**
- **Real-time Responses**: Fast Groq AI streaming
- **Beautiful UI**: Jetpack Compose + Material 3
- **Typing Indicators**: Visual feedback
- **Welcome Screen**: Suggested prompts to start

### ⚙️ **Settings Panel**
- **API Key Configuration**: Secure key storage
- **Voice Toggle**: Enable/disable TTS
- **Easy Setup**: Simple, intuitive interface

---

## 🚀 Quick Start

### Download APK

1. **Visit**: [GitHub Actions](https://github.com/piashmsuf-eng/JARVIS-ANDROID/actions)
2. **Latest workflow** → Download **JARVIS-Debug-APK**
3. **Install** on Android device (min SDK 26, Android 8.0+)

### Setup

1. **Get Groq API Key** (FREE):
   - Visit: [https://console.groq.com/keys](https://console.groq.com/keys)
   - Sign in → Create API Key
   - Copy key: `gsk_...`

2. **Configure in App**:
   - Open JARVIS app
   - Tap **Settings** (gear icon)
   - Paste your Groq API key
   - Toggle voice if desired
   - Tap Back

3. **Start Chatting**:
   - Type "Hello, who are you?"
   - JARVIS responds with voice!

---

## 🛠️ Build from Source

### Prerequisites
- **Android Studio** (Hedgehog or newer)
- **JDK 17**
- **Android SDK** (API 34)

### Steps

```bash
# Clone
git clone https://github.com/piashmsuf-eng/JARVIS-ANDROID.git
cd JARVIS-ANDROID

# Open in Android Studio
# OR build via command line:
./gradlew assembleDebug

# APK: app/build/outputs/apk/debug/app-debug.apk
```

---

## 📱 Usage

### Example Conversations

**General Questions:**
- "Tell me about yourself"
- "What can you help me with?"
- "Explain quantum physics"

**Creative Tasks:**
- "Write me a poem"
- "Tell me a joke"
- "Create a short story"

**Coding Help:**
- "Explain recursion"
- "How do I use coroutines in Kotlin?"
- "Debug this code snippet"

**Casual Chat:**
- "How was your day?"
- "Tell me something interesting"
- "What do you think about AI?"

---

## 🎨 Tech Stack

- **Language**: Kotlin 1.9.20
- **UI**: Jetpack Compose + Material 3
- **Networking**: OkHttp + Retrofit + Gson
- **AI**: Groq API (Llama 3.3 70B)
- **Voice**: Android TTS
- **Build**: Gradle 8.2, Android SDK 34
- **CI/CD**: GitHub Actions

---

## 🧠 JARVIS Personality

JARVIS is designed with a unique personality:
- ✅ Warm, charming, intelligent
- ✅ Emotionally aware and empathetic
- ✅ Subtle romantic warmth (tasteful, respectful)
- ✅ Helpful and supportive
- ✅ Natural, human-like speech
- ❌ Never robotic or cold
- ❌ No explicit/inappropriate content
- ❌ No possessive/manipulative behavior

---

## ⚙️ Configuration

### API Key
Stored securely in SharedPreferences as `groq_api_key`

### Voice Settings
Toggle voice output in Settings or top bar

### Models
Currently uses: `llama-3.3-70b-versatile`  
To change: Edit `GroqAIClient.kt` line 114

---

## 📂 Project Structure

```
JARVIS-ANDROID/
├── app/
│   ├── src/main/
│   │   ├── java/com/jarvis/chatbot/
│   │   │   ├── MainActivity.kt          # Main UI + Chat logic
│   │   │   ├── ai/
│   │   │   │   └── GroqAIClient.kt      # Groq AI integration
│   │   │   └── voice/
│   │   │       └── JarvisTTS.kt         # Voice output
│   │   ├── res/                         # Resources
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── .github/workflows/
│   └── android.yml                      # CI/CD
└── README.md
```

---

## 🆘 Troubleshooting

### "API error: 401"
- Check Groq API key is correct
- Verify key has no spaces
- Get new key from console.groq.com

### Voice not working
- Check device TTS is installed
- Go to Android Settings → Language → Text-to-Speech
- Install voice data if needed

### Build fails
- Ensure JDK 17 installed
- Check Android SDK installed
- Run: `./gradlew clean build`

---

## 🤝 Contributing

Contributions welcome! Please:
1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push and create PR

---

## 📄 License

MIT License - Free to use, modify, distribute

---

## 🔗 Related Projects

- **JARVIS Web**: [github.com/piashmsuf-eng/JARVIS-WEB-CHATBOT](https://github.com/piashmsuf-eng/JARVIS-WEB-CHATBOT)
- **RUDRA**: [github.com/piashmsuf-eng/RUDRA-INTELLIGENT-ASSISTANT](https://github.com/piashmsuf-eng/RUDRA-INTELLIGENT-ASSISTANT)

---

## 🆘 Support

- **Issues**: [GitHub Issues](https://github.com/piashmsuf-eng/JARVIS-ANDROID/issues)
- **Groq Docs**: [console.groq.com/docs](https://console.groq.com/docs)

---

**Built with ❤️ | Powered by Groq AI**
