# Guitar Practice Companion

A full-stack application built around a production-style Spring Boot backend, integrating with the Spotify Web API to help guitarists track their practice sessions. Users authenticate via Spotify OAuth2, log their practice sessions, and the backend automatically manages a personalised Spotify playlist containing all practiced tracks. Backend-first architecture with a React frontend included for completeness/manual testing.

---------------------------------------------------------------

Features

Backend (Primary Focus):
- Spotify OAuth2 login (Spring Security)
- REST API for practice session management
- Full CRUD operations with permission enforcement
- Automatic “Practice Playlist” creation and maintenance on Spotify
- Calls to Spotify Web API for tracks, search, playlists, and follow-status
- Structured exception handling with custom errors
- Database persistence using JPA/Hibernate
- Comprehensive unit test suite:
    - Controllers (WebMvcTest)
    - Services
    - Spotify API client (MockWebServer)
    - Global exception handling

Frontend (Lightweight):
- React UI to interact with backend APIs
- Search tracks, create/edit/delete practice sessions
- Session details, error banners, auth-state detection
- Minimal styling (intended as a functional test client)

---------------------------------------------------------------

Architecture Overview

- React Frontend
- Spring Boot Backend (GuitarPracticeCompanionApplication):
  - OAuth2 login with Spotify  
  - REST API for practice sessions and Spotify integration  
- Spotify Web API:
  - Retrieves track and playlist data  
  - Adds tracks to playlists  
- Database (JPA + Hibernate):
  - Persists Spotify users, tracks, and practice sessions  

---------------------------------------------------------------

Technologies Used

Backend:
- Java 17  
- Spring Boot 3  
- Spring Security (OAuth2 Client)  
- Spring Web (REST)  
- Spring Data JPA / Hibernate  
- Spotify Web API  
- Maven  

Database:
- MySQL  

Testing:
- JUnit 5  
- Mockito  
- MockWebServer  

Frontend:
- React 18

---------------------------------------------------------------

Testing Overview

The backend includes a complete unit test suite covering all major logic paths.

Tested Components:
- SpotifyClient (MockWebServer)
- SpotifyService
- PracticeSessionService
- UserService
- SpotifyController (WebMvcTest)
- PracticeSessionController (WebMvcTest)
- GlobalExceptionHandler

All major happy-path and error-path branches covered, including authentication mocking.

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

Running the Project

Backend:
```bash
cd backend
mvn spring-boot:run
```
Server runs on:
http://127.0.0.1:8080


Frontend:
```bash
cd frontend
npm install
npm run dev
```
Frontend runs on:
http://127.0.0.1:5173

---------------------------------------------------------------

Possible/Future Enhancements

- Full integration test suite covering Spring Security, database persistence (H2 for testing), and end-to-end Spotify API interactions.
- AI-generated summaries of practice session notes to highlight strengths, weaknesses, and recommended focus areas for future sessions.

---------------------------------------------------------------

License

MIT - free for use and modification.
