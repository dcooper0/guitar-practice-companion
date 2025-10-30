# Guitar Practice Companion

A Spring Boot backend application integrating with the Spotify Web API to help guitarists manage and track their practice sessions.  
Automatically creates and maintains a personalised Spotify playlist based on songs you’ve practiced.

---------------------------------------------------------------

Core Idea

Authenticate with your Spotify account, log your guitar practice sessions, and have the app:
- Save each practice session (song, date, notes, difficulty, duration).
- Automatically add practiced tracks to your personal “Guitar Practice” Spotify playlist.
- Fetch existing playlists and tracks via the Spotify API.
- Keep data consistent in a local database.

---------------------------------------------------------------

Architecture Overview

Frontend of choice
|
v
GuitarPracticeCompanionApplication  
- OAuth2 login with Spotify  
- REST API for practice sessions and Spotify integration  
|
v
Spotify Web API  
- Retrieves track and playlist data  
- Adds tracks to playlists  
|
v
Database (JPA + Hibernate)  
- Persists Spotify users, tracks, and practice sessions  

---------------------------------------------------------------

Technologies Used

- Java 17  
- Spring Boot 3  
- Spring Security OAuth2 Client  
- Spring Web + REST  
- Spring Data JPA / Hibernate  
- Spotify Web API  
- MSQL (or any JPA-compatible DB)  
- Maven  

---------------------------------------------------------------

Key Components

**Controllers**
- `SpotifyController` - Manages Spotify API operations (search, playlists, add track).  
- `PracticeSessionController` - CRUD endpoints for practice sessions.

**Services**
- `SpotifyClient` - Handles all Spotify API requests (search, playlists, follow, add track).  
- `SpotifyService` - Business logic around playlists and track management.  
- `PracticeSessionService` - Manages practice session persistence and synchronization with playlists.  
- `UserService` - Persists Spotify user info post-login.

**Entities**
- `SpotifyUser` - Represents an authenticated Spotify user.  
- `SpotifyTrack` - Stored track metadata.  
- `PracticeSession` - Records practice details (track, date, notes, difficulty, duration).

**Config**
- `SecurityConfig` - Secures endpoints, enforces Spotify OAuth2 login.  
- `RestClientConfig` - Configures `RestClient` for Spotify API.  

**Error Handling**
- Centralised with `GlobalExceptionHandler`.  
- Custom exceptions:  
  - `SpotifyApiException`  
  - `PracticeSessionNotFoundException`  
  - `UnauthorisedActionException`  
  - `SpotifyTrackNotFoundException`  

---------------------------------------------------------------

Data Flow

1. User logs in via Spotify OAuth2.  
2. The app saves user details to the database.  
3. When a user records a practice session:
   - The track is verified/added in the database.
   - The app ensures the track is in the user’s Spotify “practice” playlist.
   - The session is persisted locally.  
4. Users can view, update, or delete sessions via REST endpoints.

---------------------------------------------------------------

Example API Usage

**Record a practice session**

`POST /api/recordPracticeSession`

```json
{
  "spotifyTrackId": "3n3Ppam7vgaVa1iaRUc9Lp",
  "artist": "Metallica",
  "trackName": "Nothing Else Matters",
  "date": "2025-10-29",
  "durationMinutes": 45,
  "notes": "Focused on intro picking accuracy",
  "difficulty": 7
}
```

**Search for tracks**

`POST /api/searchForTracks?artist=Metallica&song=Fade%20to%20Black`

**Get practice playlist**

`GET /api/getUsersPracticePlaylist`

---------------------------------------------------------------

Configuration

Copy `src/main/resources/application-template.properties` to `src/main/resources/application.properties`, fill in your local environment variables/credentials.  

---------------------------------------------------------------

Logging Highlights

- Consistent structured logging with SLF4J.  
- Logs Spotify API interactions, database updates, and exceptions.  
- Full traceability across request lifecycle (auth, track fetch, playlist update, session persistence).

---------------------------------------------------------------

Possible Enhancements

- Dashboard for session analytics.  
- Export practice history to CSV or JSON.  
- Caching layer for Spotify API responses.  
- AI Summary of practise session notes.

---------------------------------------------------------------

License

MIT - free for use and modification.
