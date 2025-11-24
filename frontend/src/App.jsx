import { useEffect, useState, useRef} from "react";
import SearchBar from "./components/SearchBar";
import SearchResults from "./components/SearchResults";
import PracticeSessionForm from "./components/NewPracticeSessionForm";
import PracticeSessionEditForm from "./components/EditPracticeSessionForm";
import PracticeSessionList from "./components/PracticeSessionList";
import useAuth from "./hooks/useAuth";
import ErrorBanner from "./components/ErrorBanner";
import LoginPage from "./components/LoginPage";
import LoadingScreen from "./components/LoadingScreen";
import PracticeSessionDetails from "./components/PracticeSessionDetails";


function App() {

  const [sessions, setSessions] = useState([]);
  const [results, setResults] = useState([]);
  const [trackId, setTrackId] = useState("");
  const {loading, isAuthenticated} = useAuth();
  const [searchLoading, setSearchLoading] = useState(false);
  const [sessionsLoading, setSessionsLoading] = useState(false);
  const [addSessionLoading, setAddSessionLoading] = useState(false);
  const [deletingId, setDeletingId] = useState(null);
  const [searchError, setSearchError] = useState("");
  const [addSessionError, setAddSessionError] = useState("");
  const [editingSession, setEditingSession] = useState(null);
  const [updateSessionLoading, setUpdateSessionLoading] = useState(false);
  const [updateSessionError, setUpdateSessionError] = useState("");
  const [newSessionTrackName, setNewSessionTrackName] = useState(null);
  const [selectedSession, setSelectedSession] = useState(null);
  const [displaySearchResults, setDisplaySearchResults] = useState(false);
  const detailsRef = useRef(null);

    useEffect(() => {
    if (selectedSession && detailsRef.current) {
        detailsRef.current.scrollIntoView({ behavior: "smooth" });
    }
    }, [selectedSession]);


  function selectTrack(id, selectedTrackName){
        setTrackId(id, selectedTrackName);
        setNewSessionTrackName(selectedTrackName);
        setDisplaySearchResults(false);
  }

  useEffect(() => {
    if (!loading && isAuthenticated){
      loadSessions();
    }
  }, [loading, isAuthenticated]);








  async function handleSearch(artist, song) {    

    if (!artist || !song){
      setSearchError("Artist/Track name cannot be blank")
      return;
    }    
    setSearchError("");
    setSearchLoading(true);
    
    const params = new URLSearchParams({artist, song});

    try {
      const response = await fetch(`/api/searchForTracks?${params.toString()}`, {method:"POST", credentials:"include"});
      if (!response.ok){
        setSearchError(`Search failed (${response.status}). Check artist or track name.`);
        setResults([]);
        return;
      }

      const data = await response.json();
      if (Array.isArray(data)){
        setResults(data);
        setDisplaySearchResults(true);
        setSearchError("");
      } else {
        setResults([]);
      }

    } catch (error){
      setSearchError("Search failed. Check network.");
      console.error(error);
      setResults([]);
      return;
    } finally {
      setSearchLoading(false);
    }
  } 



  async function handleAddSession(trackId, date, difficulty, sessionDuration, notes){
    const body = {
      spotifyTrackId: trackId,
      date, 
      durationMinutes: Number(sessionDuration),
      difficulty: Number(difficulty),
      notes
    }
    setAddSessionLoading(true);

    try {
      const response = await fetch(`/api/recordPracticeSession`, 
        {method:"POST", credentials:"include", headers:{"Content-Type": "application/json"}, body:JSON.stringify(body)});

        if (!response.ok){
          setAddSessionError("Could not save session");
          return;
        } 
        setAddSessionError("");
        await loadSessions();
        console.log("Session saved");
    } catch (error){
      console.error("Add Session request failed: ", error)
    } finally {
      setAddSessionLoading(false);
      setNewSessionTrackName(false);
    }

  }

  function handleStartEditing(session){
    setUpdateSessionError("");
    setEditingSession(session);
    setNewSessionTrackName(false);
  }

  function handleDisplaySessionDetails(session){
    setSelectedSession(session);
  }


  async function handleUpdateSession(id, updatedFields){
    setUpdateSessionLoading(true);
    try {
      const response = await fetch(`/api/updatePracticeSession/${id}`, {
        method: "PATCH",
        credentials: "include",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(updatedFields),
      });

      if (!response.ok){
        console.log(response.message);
        setUpdateSessionError("Could not update session");
        return;
      }
      setUpdateSessionError("");
      setEditingSession(null);
      await loadSessions();

    } catch (error) {
      console.error("Update failed: ", error);
      setUpdateSessionError("Network error while updating session");
    } finally {
      setUpdateSessionLoading(false);
    }
  }


  async function handleDeleteSession(id){
    setEditingSession(null);
    setDeletingId(id);
    try {
      const response = await fetch (`/api/deletePracticeSession/${id}`, {method:"DELETE", credentials:"include"});
      if (!response.ok){
        console.error("Failed to delete session: ", response.status);
        return;
      }
      await loadSessions();

    } catch (error){
      console.error("Delete session request failed: ", error);
    } finally {
      setDeletingId(null);
    }
     
  }

  async function handleLogout(){
      await fetch("http://127.0.0.1:8080/logout", {
        method:"POST", 
        credentials:"include"});
      window.location.replace("/");
  }


  async function loadSessions(){
    setSessionsLoading(true);
    try {
      const response = await fetch(`/api/getPracticeSessions`, {method:"GET", credentials:"include"});
      if (!response.ok){        
        setSessions([]);
      }

      const data = await response.json();
      if (Array.isArray(data)){
        setSessions(data);
      } else {
        setSessions([]);
      }

    } catch (error) {
      console.error(error);
      setSessions([]);
    } finally {
      setSessionsLoading(false);
    }
  } 

  if (loading){
    return <LoadingScreen />
  }

  if (!isAuthenticated){
    return <LoginPage />
  }

  return (
    <div style={{ padding: "2rem", fontFamily: "sans-serif"}}>
      <button onClick={handleLogout}>Logout</button>
      <h1>Guitar Practice Companion</h1>

      <section>
        <h2>Search for a track to add a practice session</h2>
        <ErrorBanner message={searchError}></ErrorBanner>
        <SearchBar onSearch={handleSearch} loading={searchLoading}></SearchBar>
      </section>


      {displaySearchResults && (
        <section>

          <h2>Search Results</h2>
          <SearchResults onSelectTrack={selectTrack} results={results}></SearchResults>
          <button onClick={() => setDisplaySearchResults(false)}>Cancel</button>
        </section>          
      )}


      <section>
        

        {!editingSession && <ErrorBanner message={addSessionError} />}



        {!editingSession && newSessionTrackName && newSessionTrackName && (
          <>
            <PracticeSessionForm
              onAddSession={handleAddSession}
              trackId={trackId}
              trackName={newSessionTrackName}
              loading={addSessionLoading}
            />
            <button onClick={() => {setDisplaySearchResults(true), setNewSessionTrackName(null)}}>
              Back to search results
            </button>
          </>
        )}

        <h2>Practice Sessions</h2>

        {editingSession && (
          <>
            <ErrorBanner message={updateSessionError} />
            <PracticeSessionEditForm
              session={editingSession}
              loading={updateSessionLoading}
              onCancel={() => setEditingSession(null)}
              onUpdate={handleUpdateSession}
            />
          </>
        )}

        <PracticeSessionList
          onDeleteSession={handleDeleteSession}
          onEditSession={handleStartEditing}
          onViewDetails={handleDisplaySessionDetails}
          sessions={sessions}
          sessionsLoading={sessionsLoading}
          deletingId={deletingId}
        />

         {selectedSession && (
          <div ref={detailsRef}>
          <PracticeSessionDetails session={selectedSession} />
          <button onClick={() => {setSelectedSession(null)}}>Hide</button>
          </div>
          )}
      </section>
    </div>
  );
}

export default App;
