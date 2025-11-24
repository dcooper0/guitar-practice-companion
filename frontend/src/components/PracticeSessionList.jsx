export default function PracticeSessionList({onDeleteSession, onEditSession, onViewDetails, sessions, sessionsLoading, deletingId}){
  
if (sessionsLoading){
  return <p>Loading sessions..</p>
}

return(
    <div>
    {sessions.length == 0 && (
      <p>No practice sessions yet</p>
    )}

    {sessions.length > 0 && (
      <ul>
        {sessions.map(session => (
          <li key={session.id}>
            {session.date}: {session.track.artist} - {session.track.name} ({session.durationMinutes} min)
            <button onClick={() => onViewDetails(session)}>View Notes</button>
            <button onClick={() => onEditSession(session)}>Edit</button>
            <button onClick={() => onDeleteSession(session.id)} disabled={deletingId === session.id}>
              {deletingId === session.id ? "Deleting..." : "Delete"}
            </button>

            
          </li>
        ))}
        
      </ul>
    )}
    </div>
)
}