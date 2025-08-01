# eCampusPay - Android Campus Payment App

A complete Android application built in Kotlin for campus payment management with Firebase Realtime Database integration.

## Features

### Student Features
- **Login/Register**: Students can login via UID or email, or register new accounts
- **Dashboard**: Real-time display of student information, wallet balance, and recent transactions
- **Wallet Recharge**: Add money to student wallet with transaction logging
- **Transaction History**: View all transactions with detailed information
- **RFID Management**: Block/unblock RFID cards for security
- **Bottom Navigation**: Easy navigation between Home, History, and Profile

### Merchant Features
- **Login/Register**: Merchants can login via Merchant ID or register new accounts
- **Dashboard**: Real-time display of merchant information and wallet balance
- **Payment Processing**: Process student payments by entering UID and amount
- **Transaction History**: View all merchant transactions
- **Real-time Updates**: Live updates of wallet balance and transactions

## Firebase Database Structure

```json
{
  "students": {
    "UID123": {
      "name": "Abhinav",
      "roll": "238W1A5436",
      "balance": 200,
      "rfid": "AB12CD34",
      "blocked": false,
      "email": "abhinav@example.com"
    }
  },
  "merchants": {
    "MER001": {
      "name": "Canteen",
      "wallet": 1500
    }
  },
  "transactions": {
    "txn001": {
      "transactionId": "txn001",
      "from": "UID123",
      "to": "MER001",
      "amount": 50,
      "timestamp": "2025-01-25 12:00:00",
      "type": "payment"
    }
  }
}
```

## Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 24 or higher
- Firebase project with Realtime Database enabled

### Firebase Setup
1. Create a new Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Enable Realtime Database
3. Set up database rules for read/write access
4. Download `google-services.json` and replace the placeholder in `app/google-services.json`

### Database Rules
Set up Firebase Realtime Database rules:
```json
{
  "rules": {
    "students": {
      ".read": true,
      ".write": true
    },
    "merchants": {
      ".read": true,
      ".write": true
    },
    "transactions": {
      ".read": true,
      ".write": true
    }
  }
}
```

### Build and Run
1. Open the project in Android Studio
2. Sync Gradle files
3. Replace the `google-services.json` with your Firebase configuration
4. Build and run the app on an emulator or physical device

## Project Structure

```
app/
├── src/main/
│   ├── java/com/ecampuspay/app/
│   │   ├── data/
│   │   │   ├── model/
│   │   │   │   ├── Student.kt
│   │   │   │   ├── Merchant.kt
│   │   │   │   └── Transaction.kt
│   │   │   └── repository/
│   │   │       └── FirebaseRepository.kt
│   │   └── ui/
│   │       ├── MainActivity.kt
│   │       ├── adapters/
│   │       │   └── TransactionAdapter.kt
│   │       ├── student/
│   │       │   ├── StudentLoginActivity.kt
│   │       │   ├── StudentDashboardActivity.kt
│   │       │   ├── RechargeActivity.kt
│   │       │   ├── TransactionHistoryActivity.kt
│   │       │   └── StudentRegisterDialog.kt
│   │       └── merchant/
│   │           ├── MerchantLoginActivity.kt
│   │           ├── MerchantDashboardActivity.kt
│   │           ├── PaymentActivity.kt
│   │           ├── MerchantTransactionHistoryActivity.kt
│   │           └── MerchantRegisterDialog.kt
│   └── res/
│       ├── layout/
│       ├── menu/
│       ├── drawable/
│       ├── values/
│       └── mipmap/
```

## Technologies Used

- **Kotlin**: Primary programming language
- **Android Jetpack**: Modern Android development components
- **Firebase Realtime Database**: Real-time data synchronization
- **Material Design 3**: Modern UI components
- **ViewBinding**: Type-safe view binding
- **Coroutines**: Asynchronous programming
- **RecyclerView**: Efficient list display
- **Bottom Navigation**: Navigation component

## Key Features

### Real-time Data Sync
- Live updates of wallet balances
- Real-time transaction history
- Instant RFID status updates

### Security Features
- RFID card blocking/unblocking
- Transaction logging
- Balance validation

### User Experience
- Material Design 3 UI
- Intuitive navigation
- Responsive layouts
- Error handling and validation

## Testing

1. **Student Registration**: Register a new student account
2. **Student Login**: Login with UID or email
3. **Wallet Recharge**: Add money to student wallet
4. **Merchant Registration**: Register a new merchant
5. **Payment Processing**: Process student payments
6. **Transaction History**: View all transactions
7. **RFID Management**: Test blocking/unblocking RFID cards

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please open an issue in the GitHub repository. 