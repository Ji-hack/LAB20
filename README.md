# PhoneBook App – Android + PHP REST API

An Android application that reads device contacts and syncs them with a remote MySQL database via a PHP REST API.

## Features
- Read contacts from the device phonebook
- Sync contacts to a remote server (insert, detect duplicates)
- Bidirectional sync: pull contacts that exist on server but not on device
- Real-time local filtering while typing
- Server-side search by name or phone number
- Delete contacts from the server

## Tech Stack
- **Android** – Java, Retrofit 2, RecyclerView
- **Backend** – PHP 8, PDO, MySQL

## Project Structure
```
PhoneBook-App/
├── app/src/main/java/com/dev/phonebook/   # Android source
├── api/                                    # PHP endpoints
├── model/                                  # PHP model
├── service/                                # PHP service layer
└── config/                                 # Database config
```

## Setup

### Server
1. Import the SQL schema into MySQL (table: `contacts`)
2. Place the `api/`, `model/`, `service/`, `config/` folders inside your XAMPP `htdocs` directory
3. Update `config/Database.php` with your DB credentials

### Android
1. Open the project in Android Studio
2. Edit `RetrofitClient.java` – set `BASE_URL` to your machine's IP (run `ipconfig`)
3. Build and run on device or emulator (API 21+)

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `addContact.php` | Insert a contact |
| GET | `listContacts.php` | Fetch all contacts |
| GET | `findContact.php?q=` | Search contacts |
| POST | `removeContact.php` | Delete by ID |
| POST | `checkSync.php` | Bidirectional sync check |

## Requirements
- Android API 21+
- XAMPP / WAMP with PHP 8 and MySQL
- READ_CONTACTS permission granted at runtime
